package com.fiberhome.buquery.app;

import com.fiberhome.buquery.dao.ResourceDao;
import com.fiberhome.buquery.entity.ResourceEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Token管理器
 * 负责管理各资源的Token获取、缓存和刷新
 * 核心功能：
 * 1. Token缓存：使用ConcurrentHashMap缓存Token，避免频繁请求
 * 2. Token过期检查：自动检查Token是否过期，过期则重新获取
 * 3. Token刷新：调用第三方接口获取新Token
 * 4. 提前刷新：在Token过期前5分钟提前刷新，避免边界问题
 */
@Component
public class TokenManager {

    private static final Logger logger = LoggerFactory.getLogger(TokenManager.class);

    @Autowired
    private ResourceDao resourceDao;

    /** HTTP请求模板工具 */
    private RestTemplate restTemplate = new RestTemplate();

    /**
     * Token缓存
     * key: resourceCode（资源编码）
     * value: TokenInfo（Token信息和过期时间）
     */
    private Map<String, TokenInfo> tokenCache = new ConcurrentHashMap<>();

    /**
     * 获取资源的Token
     * 处理流程：
     * 1. 检查缓存中是否有Token且未过期
     * 2. 如果缓存有效，直接返回缓存的Token
     * 3. 如果缓存失效或不存在，调用refreshToken重新获取
     * @param resourceCode 资源编码
     * @return token字符串
     */
    public String getToken(String resourceCode) {
        TokenInfo tokenInfo = tokenCache.get(resourceCode);
        
        // 检查缓存是否有效
        if (tokenInfo != null && !tokenInfo.isExpired()) {
            logger.info("使用缓存Token: resourceCode={}", resourceCode);
            return tokenInfo.getToken();
        }
        
        // 缓存失效，重新获取
        return refreshToken(resourceCode);
    }

    /**
     * 刷新Token
     * 使用synchronized保证线程安全，避免并发刷新
     * 处理流程：
     * 1. 从数据库获取资源配置信息（Token URL等）
     * 2. 发送POST请求到Token接口
     * 3. 解析响应获取token和expiresIn
     * 4. 缓存Token（提前5分钟过期）
     * @param resourceCode 资源编码
     * @return 新的token字符串
     */
    public synchronized String refreshToken(String resourceCode) {
        try {
            logger.info("开始刷新Token: resourceCode={}", resourceCode);
            
            // 1. 获取资源配置
            ResourceEntity resource = resourceDao.getByResourceCode(resourceCode);
            if (resource == null) {
                throw new RuntimeException("资源不存在: " + resourceCode);
            }
            
            if (resource.getTokenUrl() == null || resource.getTokenUrl().isEmpty()) {
                throw new RuntimeException("资源未配置Token URL: " + resourceCode);
            }
            
            // 2. 请求Token接口
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<String> requestEntity = new HttpEntity<>(headers);
            
            ResponseEntity<Map> response = restTemplate.exchange(
                    resource.getTokenUrl(),
                    HttpMethod.POST,
                    requestEntity,
                    Map.class
            );
            
            // 3. 解析Token响应
            Map<String, Object> responseBody = response.getBody();
            if (responseBody == null) {
                throw new RuntimeException("Token接口响应为空: " + resourceCode);
            }
            
            // TODO: 根据实际接口响应格式调整，这里假设返回格式为 {"token": "xxx", "expiresIn": 3600}
            String token = (String) responseBody.get("token");
            if (token == null) {
                // 尝试其他常见字段名
                token = (String) responseBody.get("access_token");
            }
            
            if (token == null) {
                throw new RuntimeException("Token接口未返回token字段: " + resourceCode);
            }
            
            // 4. 获取过期时间（默认3600秒）
            int expiresIn = 3600;
            if (responseBody.containsKey("expiresIn")) {
                expiresIn = (int) responseBody.get("expiresIn");
            } else if (responseBody.containsKey("expires_in")) {
                expiresIn = (int) responseBody.get("expires_in");
            }
            
            // 5. 缓存Token（提前5分钟过期，避免边界问题）
            TokenInfo tokenInfo = new TokenInfo(token, expiresIn - 300);
            tokenCache.put(resourceCode, tokenInfo);
            
            logger.info("Token刷新成功: resourceCode={}, expiresIn={}s", resourceCode, expiresIn);
            return token;
            
        } catch (Exception e) {
            logger.error("Token刷新失败: resourceCode={}", resourceCode, e);
            throw new RuntimeException("Token刷新失败: " + e.getMessage(), e);
        }
    }

    /**
     * Token信息内部类
     * 封装Token字符串和过期时间
     */
    private static class TokenInfo {
        /** Token字符串 */
        private String token;
        /** 过期时间（秒级时间戳） */
        private long expireTime;

        /**
         * 构造方法
         * @param token Token字符串
         * @param expiresIn 过期时间（秒），从当前时间开始计算
         */
        public TokenInfo(String token, int expiresIn) {
            this.token = token;
            this.expireTime = System.currentTimeMillis() / 1000 + expiresIn;
        }

        /**
         * 获取Token字符串
         * @return Token字符串
         */
        public String getToken() {
            return token;
        }

        /**
         * 检查Token是否已过期
         * @return true表示已过期，false表示未过期
         */
        public boolean isExpired() {
            return System.currentTimeMillis() / 1000 >= expireTime;
        }
    }
}
