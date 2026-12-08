package com.hendisantika.microservice.apigateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * The Main Spring Boot Application class which does the following
 * <ol>
 * <li>Act as a Eureka client; this behavior is provided by the
 * {@link EnableDiscoveryClient} annotation.</li>
 * <li>Act as an API gateway powered by Spring Cloud Gateway Server WebMVC
 * (successor of Netflix Zuul). Routes are defined in {@code application.yml}
 * and resolved through Eureka using {@code lb://} URIs.</li>
 * <li>Act as an OAuth2 client (single sign on) against the auth-server and
 * relay the access token downstream using the {@code TokenRelay} filter.</li>
 * </ol>
 *
 * @author hendisantika
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // @formatter:off
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(authz -> authz
                        .requestMatchers("/*.html", "/login", "/actuator/health/**").permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2Login(Customizer.withDefaults())
                .logout(logout -> logout.logoutSuccessUrl("/login?logout"));
        // @formatter:on
        return http.build();
    }

}
