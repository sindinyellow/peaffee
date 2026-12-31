package com.peaffee.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient paypalRestClient(PaypalProperties props) {
        String base = "live".equals(props.mode())
                ? "https://api-m.paypal.com"
                : "https://api-m.sandbox.paypal.com";
        var http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
        var factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(12));
        return RestClient.builder().baseUrl(base).requestFactory(factory).build();
    }
}
