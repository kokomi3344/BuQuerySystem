package com.fiberhome.buquery.filter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.fiberhome.buquery.util.AesUtil;
import com.fiberhome.buquery.util.RsaUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.*;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class DecryptFilter implements Filter {

    private static final Logger logger = LoggerFactory.getLogger(DecryptFilter.class);

    private static final Set<String> EXCLUDE_URLS = new HashSet<>(Arrays.asList(
            "/buquery/api/admin/publicKey",
            "/buquery/api/admin/encryptEnabled"
    ));

    private boolean encryptEnabled = true;

    public void setEncryptEnabled(boolean encryptEnabled) {
        this.encryptEnabled = encryptEnabled;
    }

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String requestURI = httpRequest.getRequestURI();

        if (EXCLUDE_URLS.contains(requestURI)) {
            chain.doFilter(request, response);
            return;
        }

        if (!requestURI.startsWith("/buquery/api/")) {
            chain.doFilter(request, response);
            return;
        }

        if (!encryptEnabled) {
            chain.doFilter(request, response);
            return;
        }

        String method = httpRequest.getMethod();
        String encryptedParam = null;
        String encryptedKey = null;
        byte[] cachedBody = null;

        if ("GET".equalsIgnoreCase(method)) {
            encryptedParam = httpRequest.getParameter("_ep");
            encryptedKey = httpRequest.getParameter("_key");
            logger.info("收到GET加密请求：{}，_ep={}，_key={}", requestURI,
                encryptedParam != null ? encryptedParam.substring(0, Math.min(encryptedParam.length(), 30)) + "..." : "null",
                encryptedKey != null ? encryptedKey.substring(0, Math.min(encryptedKey.length(), 30)) + "..." : "null");
        } else if ("POST".equalsIgnoreCase(method)) {
            cachedBody = readBodyBytes(httpRequest);
            String contentType = httpRequest.getContentType();
            if (contentType != null && contentType.contains("application/json")) {
                if (cachedBody != null && cachedBody.length > 0) {
                    try {
                        String bodyStr = new String(cachedBody, StandardCharsets.UTF_8);
                        JSONObject jsonBody = JSON.parseObject(bodyStr);
                        if (jsonBody != null) {
                            encryptedParam = jsonBody.getString("_ep");
                            encryptedKey = jsonBody.getString("_key");
                        }
                    } catch (Exception e) {
                        chain.doFilter(new CachedBodyRequestWrapper(httpRequest, cachedBody), response);
                        return;
                    }
                }
            } else {
                encryptedParam = httpRequest.getParameter("_ep");
                encryptedKey = httpRequest.getParameter("_key");
            }
        }

        if (encryptedParam == null) {
            if ("POST".equalsIgnoreCase(method) && cachedBody != null) {
                chain.doFilter(new CachedBodyRequestWrapper(httpRequest, cachedBody), response);
            } else {
                chain.doFilter(request, response);
            }
            return;
        }

        try {
            String decryptedData;
            Map<String, String> decryptedParams = new HashMap<>();

            if (encryptedKey != null) {
                //logger.info("使用RSA+AES解密：{}", requestURI);
                byte[] decryptedKeyBytes = RsaUtil.decryptWithPrivateKey(encryptedKey);
                String aesKeyBase64 = new String(decryptedKeyBytes, StandardCharsets.UTF_8);
                decryptedData = AesUtil.decrypt(encryptedParam, aesKeyBase64);
                //logger.info("RSA+AES解密原始数据：{}", decryptedData);
                JSONObject jsonParams = JSON.parseObject(decryptedData);
                if (jsonParams != null) {
                    for (String key : jsonParams.keySet()) {
                        Object value = jsonParams.get(key);
                        if (value != null) {
                            decryptedParams.put(key, value.toString());
                        }
                    }
                }
            } else {
                logger.info("使用固定AES密钥解密：{}", requestURI);
                decryptedData = AesUtil.decryptWithFixedKey(encryptedParam);
                logger.info("固定AES解密原始数据：{}", decryptedData);
                String[] pairs = decryptedData.split("&");
                for (String pair : pairs) {
                    int idx = pair.indexOf('=');
                    if (idx > 0) {
                        String key = java.net.URLDecoder.decode(pair.substring(0, idx), "UTF-8");
                        String value = java.net.URLDecoder.decode(pair.substring(idx + 1), "UTF-8");
                        decryptedParams.put(key, value);
                    }
                }
            }

            if ("GET".equalsIgnoreCase(method)) {
                HttpServletRequest wrappedRequest = new DecryptedGetRequestWrapper(httpRequest, decryptedParams);
                logger.info("请求参数解密成功：{} {}，解密参数：{}", method, requestURI, decryptedParams);
                chain.doFilter(wrappedRequest, response);
            } else {
                HttpServletRequest wrappedRequest = new DecryptedPostRequestWrapper(httpRequest, JSON.toJSONString(decryptedParams));
                logger.info("请求参数解密成功：{} {}，解密参数：{}", method, requestURI, decryptedParams);
                chain.doFilter(wrappedRequest, response);
            }
        } catch (Exception e) {
            logger.error("请求参数解密失败: {}", requestURI, e);
            if ("POST".equalsIgnoreCase(method) && cachedBody != null) {
                chain.doFilter(new CachedBodyRequestWrapper(httpRequest, cachedBody), response);
            } else {
                chain.doFilter(request, response);
            }
        }
    }

    private byte[] readBodyBytes(HttpServletRequest request) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (InputStream is = request.getInputStream()) {
            byte[] buffer = new byte[1024];
            int len;
            while ((len = is.read(buffer)) != -1) {
                baos.write(buffer, 0, len);
            }
        }
        return baos.toByteArray();
    }

    @Override
    public void destroy() {
    }

    private static class CachedBodyRequestWrapper extends HttpServletRequestWrapper {
        private final byte[] body;

        CachedBodyRequestWrapper(HttpServletRequest request, byte[] body) {
            super(request);
            this.body = body;
        }

        @Override
        public ServletInputStream getInputStream() throws IOException {
            final ByteArrayInputStream bais = new ByteArrayInputStream(body);
            return new ServletInputStream() {
                @Override
                public boolean isFinished() {
                    return bais.available() == 0;
                }

                @Override
                public boolean isReady() {
                    return true;
                }

                @Override
                public void setReadListener(ReadListener readListener) {
                }

                @Override
                public int read() throws IOException {
                    return bais.read();
                }
            };
        }

        @Override
        public BufferedReader getReader() throws IOException {
            return new BufferedReader(new InputStreamReader(getInputStream(), StandardCharsets.UTF_8));
        }

        @Override
        public int getContentLength() {
            return body.length;
        }

        @Override
        public long getContentLengthLong() {
            return body.length;
        }
    }

    private static class DecryptedGetRequestWrapper extends HttpServletRequestWrapper {
        private final Map<String, String[]> params;

        @SuppressWarnings("unchecked")
        DecryptedGetRequestWrapper(HttpServletRequest request, Map<String, String> decryptedParams) {
            super(request);
            Map<String, String[]> paramMap = new HashMap<>(request.getParameterMap());
            paramMap.remove("_ep");
            paramMap.remove("_key");

            if (decryptedParams != null) {
                for (Map.Entry<String, String> entry : decryptedParams.entrySet()) {
                    String key = entry.getKey();
                    String value = entry.getValue();
                    if (value != null) {
                        paramMap.put(key, new String[]{value});
                    }
                }
            }
            this.params = paramMap;
        }

        @Override
        public String getParameter(String name) {
            String[] values = params.get(name);
            return values != null && values.length > 0 ? values[0] : null;
        }

        @Override
        public Map<String, String[]> getParameterMap() {
            return Collections.unmodifiableMap(params);
        }

        @Override
        public Enumeration<String> getParameterNames() {
            return Collections.enumeration(params.keySet());
        }

        @Override
        public String[] getParameterValues(String name) {
            return params.get(name);
        }
    }

    private static class DecryptedPostRequestWrapper extends HttpServletRequestWrapper {
        private final byte[] body;

        DecryptedPostRequestWrapper(HttpServletRequest request, String decryptedJson) {
            super(request);
            this.body = decryptedJson.getBytes(StandardCharsets.UTF_8);
        }

        @Override
        public ServletInputStream getInputStream() throws IOException {
            final ByteArrayInputStream bais = new ByteArrayInputStream(body);
            return new ServletInputStream() {
                @Override
                public boolean isFinished() {
                    return bais.available() == 0;
                }

                @Override
                public boolean isReady() {
                    return true;
                }

                @Override
                public void setReadListener(ReadListener readListener) {
                }

                @Override
                public int read() throws IOException {
                    return bais.read();
                }
            };
        }

        @Override
        public BufferedReader getReader() throws IOException {
            return new BufferedReader(new InputStreamReader(getInputStream(), StandardCharsets.UTF_8));
        }

        @Override
        public int getContentLength() {
            return body.length;
        }

        @Override
        public long getContentLengthLong() {
            return body.length;
        }

        @Override
        public String getContentType() {
            return "application/json;charset=UTF-8";
        }
    }
}
