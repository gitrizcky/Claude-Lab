package com.orderservice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
@ConfigurationProperties(prefix = "app.backend")
@Data
public class BackendSystemProperties {

    private List<BackendSystem> systems = new ArrayList<>();

    @Data
    public static class BackendSystem {
        private String name;
        private String url;
        private boolean enabled;
    }
}
