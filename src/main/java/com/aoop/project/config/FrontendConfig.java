package com.aoop.project.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
class FrontendConfig implements WebMvcConfigurer {
    // Direct visits and reloads use React Router. Never forward API requests.
    static final String[] ROUTES = {
            "/", "/login", "/signup", "/admin/{page}", "/donor/{page}",
            "/ngo/{page}", "/volunteer/{page}"
    };

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        for (String path : ROUTES) {
            registry.addViewController(path).setViewName("forward:/index.html");
        }
    }
}
