package com.hendisantika.microservices.authserver;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.provisioning.UserDetailsManager;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "eureka.client.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:auth;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
class AuthServerApplicationTests {

    @Autowired
    private RegisteredClientRepository registeredClientRepository;

    @Autowired
    private UserDetailsManager userDetailsManager;

    @Test
    void contextLoads() {
        assertThat(registeredClientRepository.findByClientId("acme")).isNotNull();
        assertThat(userDetailsManager.userExists("dave")).isTrue();
        assertThat(userDetailsManager.userExists("anil")).isTrue();
    }

}
