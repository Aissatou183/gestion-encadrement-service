package com.uasz.gestion_encadrement_service.client;

import com.uasz.gestion_encadrement_service.dto.UtilisateurResponse;
import com.uasz.gestion_encadrement_service.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class UtilisateurClient {

    private final RestTemplate restTemplate;

    @Value("${services.utilisateur.url}")
    private String utilisateurServiceUrl;

    public UtilisateurResponse getUtilisateur(Long id, String token) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);
            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<UtilisateurResponse> response = restTemplate.exchange(
                    utilisateurServiceUrl + "/utilisateurs/" + id,
                    HttpMethod.GET,
                    entity,
                    UtilisateurResponse.class
            );

            return response.getBody();
        } catch (Exception e) {
            throw new BadRequestException("Impossible de récupérer l'utilisateur : " + id);
        }
    }
}
