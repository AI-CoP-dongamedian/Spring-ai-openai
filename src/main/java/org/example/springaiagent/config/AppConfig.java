package org.example.springaiagent.config;

import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

/**
 * 애플리케이션 공통 빈(Bean) 설정 클래스.
 * 도구(Tool)들이 외부 HTTP API를 호출할 때 쓰는 RestTemplate을 여기서 한 번만 만들어 공유한다.
 */
@Configuration
public class AppConfig {

    /**
     * HTTP 호출용 RestTemplate 빈 등록.
     * WeatherTools, CurrencyTools 가 생성자 주입으로 이 빈을 받아 외부 API를 호출한다.
     * RestTemplateBuilder는 스프링 부트가 기본 설정(타임아웃 등)을 적용해 주는 빌더.
     */
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder.build();
    }
}
