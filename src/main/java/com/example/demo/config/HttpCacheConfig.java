package com.example.demo.config;

import java.io.IOException;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.filter.ShallowEtagHeaderFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
public class HttpCacheConfig {

    @Bean
    public FilterRegistrationBean<ShallowEtagHeaderFilter> etagFilter() {
        FilterRegistrationBean<ShallowEtagHeaderFilter> reg = new FilterRegistrationBean<>(new ShallowEtagHeaderFilter());
        reg.addUrlPatterns("/veiculos", "/veiculos/*", "/motoristas", "/motoristas/*");
        reg.setName("etagFilterFrota");
        reg.setOrder(2);
        return reg;
    }

    //define cache control nos GETs de /veiculos e /motoristas
    @Bean
    public FilterRegistrationBean<OncePerRequestFilter> cacheControlFilter() {
        OncePerRequestFilter filtro = new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res,
                    FilterChain chain) throws ServletException, IOException {
                if ("GET".equals(req.getMethod())) {
                    res.setHeader("Cache-Control", "no-cache");
                }
                chain.doFilter(req, res);
            }
        };
        FilterRegistrationBean<OncePerRequestFilter> reg = new FilterRegistrationBean<>(filtro);
        reg.addUrlPatterns("/veiculos", "/veiculos/*", "/motoristas", "/motoristas/*");
        reg.setName("cacheControlFrota");
        reg.setOrder(1);
        return reg;
    }
}