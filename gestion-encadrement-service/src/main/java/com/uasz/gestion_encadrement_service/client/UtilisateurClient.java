package com.uasz.gestion_encadrement_service.client;

import com.uasz.gestion_encadrement_service.dto.UtilisateurResponse;
import com.uasz.gestion_encadrement_service.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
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
            headers.setContentType(MediaType.APPLICATION_JSON);

            if (token != null && !token.isBlank()) {
                headers.setBearerAuth(token);
            }

            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<UtilisateurResponse> response = restTemplate.exchange(
                    utilisateurServiceUrl + "/utilisateurs/" + id,
                    HttpMethod.GET,
                    entity,
                    UtilisateurResponse.class
            );

            if (response.getBody() == null) {
                throw new BadRequestException("Utilisateur introuvable");
            }

            return response.getBody();

        } catch (HttpClientErrorException e) {
            e.printStackTrace();
            throw new BadRequestException(
                    "Erreur client lors de la récupération de l'utilisateur "
                            + id + " : " + e.getStatusCode()
                            + " - " + e.getResponseBodyAsString()
            );

        } catch (HttpServerErrorException e) {
            e.printStackTrace();
            throw new BadRequestException(
                    "Erreur serveur du service utilisateur pour l'utilisateur "
                            + id + " : " + e.getStatusCode()
                            + " - " + e.getResponseBodyAsString()
            );

        } catch (Exception e) {
            e.printStackTrace();
            throw new BadRequestException(
                    "Impossible de récupérer l'utilisateur " + id + " : " + e.getMessage()
            );
        }
    }
}