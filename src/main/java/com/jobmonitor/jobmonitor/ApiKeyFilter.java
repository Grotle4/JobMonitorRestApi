package com.jobmonitor.jobmonitor;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Component
public class ApiKeyFilter extends OncePerRequestFilter {

    private final byte[] apiKey;

    public ApiKeyFilter(@Value("${jobmonitor.api-key:}") String apiKey){
        this.apiKey = apiKey.getBytes(StandardCharsets.UTF_8);
        if (apiKey.isBlank()){
            LoggerFactory.getLogger(ApiKeyFilter.class)
                    .warn("jobmonitor.api-key is not set: the API accepts unauthenticated requests");
        }
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        if (apiKey.length > 0 && !matches(request.getHeader("API-Key"))){
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Missing or invalid API key");
            return;
        }
        chain.doFilter(request, response);
    }

    private boolean matches(String supplied){
        return supplied != null
                && MessageDigest.isEqual(apiKey, supplied.getBytes(StandardCharsets.UTF_8));
    }
}
