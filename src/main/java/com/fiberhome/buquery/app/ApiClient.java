package com.fiberhome.buquery.app;

import com.fiberhome.buquery.dao.ResourceDao;
import com.fiberhome.buquery.dao.ResourceParamDao;
import com.fiberhome.buquery.entity.ResourceEntity;
import com.fiberhome.buquery.entity.ResourceParamEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 第三方API客户端
 * 负责向第三方接口发送HTTP请求，获取查询数据
 * 支持Token认证、参数转换、测试接口等功能
 * 工作流程：获取Token -> 转换参数 -> 发送POST请求 -> 返回响应数据
 */
@Component
public class ApiClient {

    private static final Logger logger = LoggerFactory.getLogger(ApiClient.class);

    /** 测试接口1的URL */
    private static final String TEST_API_URL_1 = "http://localhost:8080/api/test/interface1";
    /** 测试接口2的URL */
    private static final String TEST_API_URL_2 = "http://localhost:8080/api/test/interface2";
    /** 测试接口3的URL */
    private static final String TEST_API_URL_3 = "http://localhost:8080/api/test/interface3";

    @Autowired
    private ResourceDao resourceDao;

    @Autowired
    private ResourceParamDao resourceParamDao;

    @Autowired
    private TokenManager tokenManager;

    /** HTTP请求模板工具 */
    private RestTemplate restTemplate = new RestTemplate();

    /**
     * 请求第三方接口获取数据
     * 处理流程：
     * 1. 检查是否为测试接口，如果是则使用测试接口
     * 2. 从数据库获取资源配置信息
     * 3. 如果需要Token，则通过TokenManager获取
     * 4. 转换查询参数为接口所需参数格式
     * 5. 构造HTTP POST请求并发送
     * 6. 返回接口响应数据
     * @param resourceCode 资源编码
     * @param queryType 查询类型
     * @param queryValue 查询值
     * @return 接口返回的JSON数据
     */
    public String requestData(String resourceCode, String queryType, String queryValue) {
        try {
            logger.info("开始请求接口: resourceCode={}, queryType={}, queryValue={}", resourceCode, queryType, queryValue);

            String testApiUrl = getTestApiUrl(resourceCode);
            if (testApiUrl != null) {
                logger.info("使用测试接口: {}", testApiUrl);
                return requestTestData(testApiUrl, queryType, queryValue);
            }

            ResourceEntity resource = resourceDao.getByResourceCode(resourceCode);
            if (resource == null) {
                logger.error("资源不存在: resourceCode={}", resourceCode);
                throw new RuntimeException("资源不存在: " + resourceCode);
            }

            String token = null;
            if (resource.getNeedToken() == 1) {
                token = tokenManager.getToken(resourceCode);
                logger.info("获取Token成功: resourceCode={}", resourceCode);
            }

            Map<String, String> apiParams = convertParams(resourceCode, queryType, queryValue);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            if (token != null) {
                headers.set("Authorization", "Bearer " + token);
            }

            HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(apiParams, headers);

            logger.info("发送请求到: {}", resource.getApiUrl());
            ResponseEntity<String> response = restTemplate.exchange(
                    resource.getApiUrl(),
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            String responseData = response.getBody();
            logger.info("接口响应: resourceCode={}, response={}", resourceCode, responseData);
            return responseData;

        } catch (Exception e) {
            logger.error("请求接口失败: resourceCode={}", resourceCode, e);
            throw new RuntimeException("请求接口失败: " + e.getMessage(), e);
        }
    }

    /**
     * 获取测试接口URL
     * 根据资源编码判断是否使用测试接口
     * @param resourceCode 资源编码
     * @return 测试接口URL，如果不是测试接口则返回null
     */
    private String getTestApiUrl(String resourceCode) {
        if ("interface1".equals(resourceCode) || "interface1".equalsIgnoreCase(resourceCode)) {
            return TEST_API_URL_1;
        } else if ("interface2".equals(resourceCode) || "interface2".equalsIgnoreCase(resourceCode)) {
            return TEST_API_URL_2;
        } else if ("interface3".equals(resourceCode) || "interface3".equalsIgnoreCase(resourceCode)) {
            return TEST_API_URL_3;
        }
        return null;
    }

    /**
     * 请求测试接口
     * 用于开发和调试阶段，模拟第三方接口返回数据
     * @param apiUrl 测试接口URL
     * @param queryType 查询类型
     * @param queryValue 查询值
     * @return 测试接口返回的JSON数据
     */
    private String requestTestData(String apiUrl, String queryType, String queryValue) {
        try {
            Map<String, String> params = new HashMap<>();
            params.put("queryType", queryType);
            params.put("queryValue", queryValue);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, String>> requestEntity = new HttpEntity<>(params, headers);

            logger.info("请求测试接口: {} params={}", apiUrl, params);
            ResponseEntity<String> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.POST,
                    requestEntity,
                    String.class
            );

            return response.getBody();
        } catch (Exception e) {
            logger.error("请求测试接口失败: {}", apiUrl, e);
            throw new RuntimeException("请求测试接口失败: " + e.getMessage(), e);
        }
    }

    /**
     * 转换查询参数为第三方接口所需参数格式
     * 从resource_param表查询参数映射关系，将用户输入的查询类型转换为接口实际需要的参数名
     * 例如：用户输入mobile，接口实际需要sein
     * @param resourceCode 资源编码
     * @param queryType 查询类型
     * @param queryValue 查询值
     * @return 转换后的参数Map
     */
    private Map<String, String> convertParams(String resourceCode, String queryType, String queryValue) {
        Map<String, String> apiParams = new HashMap<>();

        try {
            List<ResourceParamEntity> paramList = resourceParamDao.getByResourceCodeAndQueryType(resourceCode, queryType);
            
            if (paramList != null && !paramList.isEmpty()) {
                for (ResourceParamEntity param : paramList) {
                    apiParams.put(param.getApiQueryType(), queryValue);
                }
            } else {
                logger.warn("未找到参数映射: resourceCode={}, queryType={}, 使用默认参数", resourceCode, queryType);
                apiParams.put(queryType, queryValue);
            }
        } catch (Exception e) {
            logger.error("参数转换失败: resourceCode={}, queryType={}", resourceCode, queryType, e);
            apiParams.put(queryType, queryValue);
        }

        return apiParams;
    }
}
