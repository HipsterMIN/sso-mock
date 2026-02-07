package kr.go.smes.sso.config;

import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "mockidp")
public class MockIdpClientsProperties {

    private List<Client> clients = new ArrayList<>();

    @Getter
    @Setter
    public static class Client {
        private String clientId;
        private List<String> redirectUris = new ArrayList<>();
        private String clientSecret;
        private List<String> allowedScopes = new ArrayList<>();
        private List<String> allowedClaims = new ArrayList<>();
        private List<String> defaultClaims = new ArrayList<>();
    }
}
