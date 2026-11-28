package com.shelfies.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AppConfig {

    //RestTemplate used to call the Python AI service, with timeouts so a stuck Python never hangs our requests
    @Bean
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5_000);   //5s to connect
        factory.setReadTimeout(30_000);     //30s to answer
        return new RestTemplate(factory);
    }

}
