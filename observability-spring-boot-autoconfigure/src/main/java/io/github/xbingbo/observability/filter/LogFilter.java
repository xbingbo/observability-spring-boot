package io.github.xbingbo.observability.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.xbingbo.observability.model.LogInfo;
import io.github.xbingbo.observability.util.IpUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

/**
 * 访问日志过滤器
 * 专门记录HTTP请求的访问日志
 */
public class LogFilter extends OncePerRequestFilter {

    private static final Logger LOGGER = LoggerFactory.getLogger(LogFilter.class);
    private final ObjectMapper objectMapper;

    public LogFilter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        // 包装Request和Response以便读取Body
        ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);

        long startTime = System.currentTimeMillis();

        try {
            MDC.put("serverIp", InetAddress.getLocalHost().getHostAddress());
            MDC.put("serverPort", String.valueOf(request.getLocalPort()));
            MDC.put("method", request.getMethod());
            MDC.put("uri", request.getRequestURI());

            // 继续过滤器链
            filterChain.doFilter(requestWrapper, responseWrapper);
        } finally {
            // 记录访问日志
            long duration = System.currentTimeMillis() - startTime;

            MDC.put("status", String.valueOf(response.getStatus()));
            MDC.put("duration", String.valueOf(duration));

            logAccess(requestWrapper, responseWrapper);

            // 必须调用copyBodyToResponse,否则响应体会丢失
            responseWrapper.copyBodyToResponse();
        }
    }

    /**
     * 记录访问日志
     */
    private void logAccess(ContentCachingRequestWrapper request, ContentCachingResponseWrapper response) {
        try {
            LogInfo accessLog = new LogInfo();

            // 请求信息
            accessLog.setQuery(request.getQueryString());
            accessLog.setClientIp(IpUtil.getClientIp(request));
            accessLog.setUserAgent(request.getHeader("User-Agent"));

            // 请求体
//            if (properties.isIncludeRequestBody()) {
//                String requestBody = getRequestBody(request);
//                if (requestBody != null && !requestBody.isEmpty()) {
//                    accessLog.setRequestBody(requestBody);
//                }
//            }

            // 响应体
//            if (properties.isIncludeResponseBody()) {
//                String responseBody = getResponseBody(response);
//                if (responseBody != null && !responseBody.isEmpty()) {
//                    accessLog.setResponseBody(responseBody);
//                }
//            }

            // 输出JSON格式日志
            String logJson = objectMapper.writeValueAsString(accessLog);

            LOGGER.info(logJson);

        } catch (Exception e) {
            // 记录日志失败不应该影响业务
            LOGGER.error("Failed to log access", e);
        }
    }


    private String getRequestBody(ContentCachingRequestWrapper request) {
        try {
            byte[] content = request.getContentAsByteArray();
            if (content.length > 0) {
                return new String(content, StandardCharsets.UTF_8);
            }
        } catch (Exception e) {
            // ignore
        }
        return null;
    }

    private String getResponseBody(ContentCachingResponseWrapper response) {
        try {
            byte[] content = response.getContentAsByteArray();
            if (content.length > 0) {
                return new String(content, StandardCharsets.UTF_8);
            }
        } catch (Exception e) {
            // ignore
        }
        return null;
    }


}
