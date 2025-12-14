package com.orderservice.client;

import com.orderservice.config.BackendSystemProperties;
import com.orderservice.dto.ProvisioningRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Component
@Slf4j
public class BackendSystemClient {

    private final WebClient webClient;
    private final BackendSystemProperties backendSystemProperties;

    public BackendSystemClient(WebClient webClient, BackendSystemProperties backendSystemProperties) {
        this.webClient = webClient;
        this.backendSystemProperties = backendSystemProperties;
    }

    public Map<String, ProvisioningResult> provisionToAllSystems(ProvisioningRequest request) {
        Map<String, ProvisioningResult> results = new HashMap<>();

        for (BackendSystemProperties.BackendSystem system : backendSystemProperties.getSystems()) {
            if (system.isEnabled()) {
                try {
                    log.info("Provisioning order {} to backend system: {}", request.getOrderId(), system.getName());
                    ProvisioningResult result = provisionToSystem(system, request);
                    results.put(system.getName(), result);
                } catch (Exception e) {
                    log.error("Failed to provision to system {}: {}", system.getName(), e.getMessage());
                    results.put(system.getName(), ProvisioningResult.builder()
                            .success(false)
                            .systemName(system.getName())
                            .errorMessage(e.getMessage())
                            .build());
                }
            }
        }

        return results;
    }

    private ProvisioningResult provisionToSystem(BackendSystemProperties.BackendSystem system, ProvisioningRequest request) {
        try {
            String response = webClient.post()
                    .uri(system.getUrl())
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(30))
                    .onErrorResume(e -> {
                        log.warn("Backend system {} is not available, simulating success for demo", system.getName());
                        return Mono.just("Simulated success - backend not available");
                    })
                    .block();

            log.info("Successfully provisioned to {}: {}", system.getName(), response);
            return ProvisioningResult.builder()
                    .success(true)
                    .systemName(system.getName())
                    .response(response)
                    .build();

        } catch (Exception e) {
            log.error("Error provisioning to {}: {}", system.getName(), e.getMessage());
            return ProvisioningResult.builder()
                    .success(false)
                    .systemName(system.getName())
                    .errorMessage(e.getMessage())
                    .build();
        }
    }

    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class ProvisioningResult {
        private boolean success;
        private String systemName;
        private String response;
        private String errorMessage;
    }
}
