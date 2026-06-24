package br.com.megasena.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.SecureRandom;

@Configuration
public class RandomConfig {

    @Bean
    SecureRandom secureRandom() {
        return new SecureRandom();
    }
}
