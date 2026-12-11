package com.alexu.cse223.labyrinth.config;

import com.alexu.cse223.labyrinth.api.GameDtoMapper;
import com.alexu.cse223.labyrinth.facade.GameFacade;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring configuration wiring the domain facade and DTO mapper as beans,
 * and allowing cross-origin requests from the Angular dev server.
 */
@Configuration
public class AppConfig implements WebMvcConfigurer {

    /**
     * Registers {@link GameFacade} as a Spring-managed bean backed by {@code GameRegistry}.
     *
     * @return the shared facade bean
     */
    @Bean
    public GameFacade gameFacade() {
        return new GameFacade();
    }

    /**
     * Registers {@link GameDtoMapper} as a Spring-managed bean.
     *
     * @return the DTO mapper bean
     */
    @Bean
    public GameDtoMapper gameDtoMapper() {
        return new GameDtoMapper();
    }

    /**
     * Enables CORS for the Angular front end running on {@code http://localhost:4200}.
     *
     * @param registry Spring's CORS registry
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:4200")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }
}