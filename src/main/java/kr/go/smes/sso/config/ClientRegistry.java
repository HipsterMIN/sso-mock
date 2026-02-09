package kr.go.smes.sso.config;

import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ClientRegistry {

    private final MockIdpClientsProperties properties;

    public Optional<MockIdpClientsProperties.Client> findClient(String clientId) {
        if (clientId == null) {
            return Optional.empty();
        }
        List<MockIdpClientsProperties.Client> clients = properties.getClients();
        if (clients == null) {
            return Optional.empty();
        }
        return clients.stream()
                .filter(client -> clientId.equals(client.getClientId()))
                .findFirst();
    }

    public boolean isClientAllowed(String clientId) {
        return findClient(clientId).isPresent();
    }

    public boolean isRedirectUriAllowed(String clientId, String redirectUri) {
        return findClient(clientId)
                .map(client -> client.getRedirectUris() != null
                        && client.getRedirectUris().contains(redirectUri))
                .orElse(false);
    }

    public List<String> getAllowedClaims(String clientId) {
        return findClient(clientId)
                .map(MockIdpClientsProperties.Client::getAllowedClaims)
                .orElse(List.of());
    }

    public List<String> getDefaultClaims(String clientId) {
        return findClient(clientId)
                .map(MockIdpClientsProperties.Client::getDefaultClaims)
                .orElse(List.of());
    }

    public List<String> getAllowedScopes(String clientId) {
        return findClient(clientId)
                .map(MockIdpClientsProperties.Client::getAllowedScopes)
                .orElse(List.of());
    }
}
