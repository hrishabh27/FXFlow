package com.fintech.converter.util;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class ClientIpResolver {

    private static final List<String> IP_HEADERS = Arrays.asList(
            "X-Forwarded-For",
            "Proxy-Client-IP",
            "WL-Proxy-Client-IP",
            "HTTP_X_FORWARDED_FOR",
            "HTTP_X_FORWARDED",
            "HTTP_X_CLUSTER_CLIENT_IP",
            "HTTP_CLIENT_IP",
            "HTTP_FORWARDED_FOR",
            "HTTP_FORWARDED",
            "HTTP_VIA",
            "REMOTE_ADDR"
    );

    public String getClientIpAddress(HttpServletRequest request) {
        for (String header : IP_HEADERS) {
            String ipFromHeader = getIpFromHeader(request, header);
            if (ipFromHeader != null && !ipFromHeader.isEmpty() && !"unknown".equalsIgnoreCase(ipFromHeader)) {
                // If header has multiple IPs, get the first one
                return ipFromHeader.contains(",") ? ipFromHeader.split(",")[0].trim() : ipFromHeader;
            }
        }
        return request.getRemoteAddr();
    }

    private String getIpFromHeader(HttpServletRequest request, String header) {
        return request.getHeader(header);
    }
}
