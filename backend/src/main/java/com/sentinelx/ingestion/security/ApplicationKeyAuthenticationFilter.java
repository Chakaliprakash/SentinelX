package com.sentinelx.ingestion.security;

import java.io.IOException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.sentinelx.application.model.MonitoredApplication;
import com.sentinelx.application.service.MonitoredApplicationService;

@Component
public class ApplicationKeyAuthenticationFilter extends OncePerRequestFilter {
    private final MonitoredApplicationService applications;

    public ApplicationKeyAuthenticationFilter(MonitoredApplicationService applications) {
        this.applications = applications;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !("POST".equalsIgnoreCase(request.getMethod())
                && "/api/v1/events/ingest".equals(request.getServletPath()));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String key = request.getHeader("X-SentinelX-Key");
        MonitoredApplication app = applications.findActiveByKey(key).orElse(null);

        if (app == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "A valid application key is required");
            return;
        }

        var authentication = new UsernamePasswordAuthenticationToken(
                app, null, java.util.List.of(
                        new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_INGESTOR")));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        chain.doFilter(request, response);
    }
}