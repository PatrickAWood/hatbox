package com.pw.hatbox.config.feign;

import com.pw.hatbox.client.NumberClient;
import org.springframework.cloud.openfeign.support.SpringMvcContract;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import reactivefeign.ReactiveContract;
import reactivefeign.webclient.WebReactiveFeign;

@Configuration
public class NumberClientConfig {

    @Bean
    public NumberClient numberClient() {
        return WebReactiveFeign.<NumberClient>builder(WebClient.builder())
                .contract(new ReactiveContract(new SpringMvcContract()))
                .target(NumberClient.class, "http://localhost:8080/number");
    }

}
