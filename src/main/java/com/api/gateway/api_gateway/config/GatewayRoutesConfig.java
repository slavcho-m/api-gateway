package com.api.gateway.api_gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayRoutesConfig {

    private final GatewayServicesProperties properties;

    public GatewayRoutesConfig(GatewayServicesProperties properties) {
        this.properties = properties;
    }

    @Bean
    public RouteLocator routeLocator(RouteLocatorBuilder builder) {
        RouteLocatorBuilder.Builder routes = builder.routes();

        properties.getServices().forEach((name, service) ->
            routes.route(name, r -> r
                .path(service.getPrefix() + "/**")
                .uri(service.getUri())
            )
        );

        return routes.build();
    }
}
