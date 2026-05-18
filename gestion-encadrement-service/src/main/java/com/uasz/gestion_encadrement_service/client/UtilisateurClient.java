package com.uasz.gestion_encadrement_service.client;

import com.uasz.gestion_encadrement_service.dto.UtilisateurResponse;
import com.uasz.gestion_encadrement_service.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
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

            ResponseEntity<UtilisateurResponse> response =
                    restTemplate.exchange(
                            utilisateurServiceUrl + "/utilisateurs/" + id,
                            HttpMethod.GET,
                            entity,
                            UtilisateurResponse.class
                    );

            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new BadRequestException(
                        "Erreur lors de la récupération de l'utilisateur"
                );
            }

            UtilisateurResponse body = response.getBody();

            if (body == null) {
                throw new BadRequestException(
                        "Utilisateur introuvable"
                );
            }

            return body;

        }

        catch (HttpClientErrorException.Forbidden e) {

            e.printStackTrace();

            throw new BadRequestException(
                    "Accès refusé au service utilisateur (403 Forbidden)"
            );
        }

        catch (HttpClientErrorException.NotFound e) {

            e.printStackTrace();

            throw new BadRequestException(
                    "Utilisateur introuvable avec l'id : " + id
            );
        }

        catch (HttpClientErrorException e) {

            e.printStackTrace();

            throw new BadRequestException(
                    "Erreur client du service utilisateur : "
                            + e.getStatusCode()
                            + " - "
                            + e.getResponseBodyAsString()
            );
        }

        catch (HttpServerErrorException e) {

            e.printStackTrace();

            throw new BadRequestException(
                    "Erreur interne du service utilisateur : "
                            + e.getStatusCode()
            );
        }

        catch (ResourceAccessException e) {

            e.printStackTrace();

            throw new BadRequestException(
                    "Impossible de contacter le service utilisateur"
            );
        }

        catch (Exception e) {

            e.printStackTrace();

            throw new BadRequestException(
                    "Erreur lors de la récupération de l'utilisateur : "
                            + e.getMessage()
            );
        }
    }
}