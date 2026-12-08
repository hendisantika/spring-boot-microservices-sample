package com.hendisantika.microservices.authserver.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Created by IntelliJ IDEA.
 * Project : auth-server
 * User: hendisantika
 * Email: hendisantika@gmail.com
 * Telegram : @hendisantika34
 * Link : s.id/hendisantika
 * Date: 09/12/26
 * Time: 02.55
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private final RegisteredClientRepository registeredClientRepository;

    private final UserDetailsManager userDetailsManager;

    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RegisteredClientRepository registeredClientRepository,
                           UserDetailsManager userDetailsManager,
                           PasswordEncoder passwordEncoder) {
        this.registeredClientRepository = registeredClientRepository;
        this.userDetailsManager = userDetailsManager;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        seedClient();
        seedUser("dave", "secret", "USER");
        seedUser("anil", "password", "ADMIN", "USER");
    }

    /**
     * Register the {@code acme} client used by the api-gateway (OAuth2 login + token relay).
     */
    private void seedClient() {
        if (registeredClientRepository.findByClientId("acme") != null) {
            return;
        }
        RegisteredClient acme = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId("acme")
                .clientSecret(passwordEncoder.encode("acmesecret"))
                .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                .redirectUri("http://localhost:8001/login/oauth2/code/acme")
                .postLogoutRedirectUri("http://localhost:8001/")
                .scope(OidcScopes.OPENID)
                .scope(OidcScopes.PROFILE)
                .clientSettings(ClientSettings.builder().requireAuthorizationConsent(true).build())
                .build();
        registeredClientRepository.save(acme);
    }

    private void seedUser(String username, String password, String... roles) {
        if (userDetailsManager.userExists(username)) {
            return;
        }
        userDetailsManager.createUser(User.withUsername(username)
                .password(passwordEncoder.encode(password))
                .roles(roles)
                .build());
    }
}
