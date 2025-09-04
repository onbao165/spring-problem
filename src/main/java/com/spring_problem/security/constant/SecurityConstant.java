package com.spring_problem.security.constant;

public class SecurityConstant {
    // Urls that don't require authentication should be added in this array
    public static final String[] WHITE_LIST_URLS = {"/api/v1/auth/**",
            "/actuator/**", // spring-boot-starter-actuator dependency auto
            "/v3/api-docs",
            "/v3/api-docs/**",
            "/swagger-resources",
            "/swagger-resources/**",
            "/configuration/ui",
            "/configuration/security",
            "/swagger-ui/**",
            "/webjars/**",
            "/swagger-ui.html"};
}
