package com.uasz.gestion_encadrement_service.client;

import com.uasz.gestion_encadrement_service.dto.SujetResponse;
import com.uasz.gestion_encadrement_service.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;

@Component
@RequiredArgsConstructor
public class SujetClient {

    private final RestTemplate restTemplate;

    @Value("${services.sujets.url}")
    private String sujetServiceUrl;

    public SujetResponse getSujet(Long id, String token) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            if (token != null && !token.isBlank()) {
                headers.setBearerAuth(token);
            }

            HttpEntity<Void> entity = new HttpEntity<>(headers);

            ResponseEntity<SujetResponse> response = restTemplate.exchange(
                    sujetServiceUrl + "/sujets/" + id,
                    HttpMethod.GET,
                    entity,
                    SujetResponse.class
            );

            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new BadRequestException("Erreur lors de la récupération du sujet");
            }

            if (response.getBody() == null) {
                throw new BadRequestException("Sujet introuvable");
            }

            return response.getBody();

        } catch (HttpClientErrorException.Forbidden e) {
            e.printStackTrace();
            throw new BadRequestException("Accès refusé au service sujets (403 Forbidden)");

        } catch (HttpClientErrorException.NotFound e) {
            e.printStackTrace();
            throw new BadRequestException("Sujet introuvable avec l'id : " + id);

        } catch (HttpClientErrorException e) {
            e.printStackTrace();
            throw new BadRequestException(
                    "Erreur client du service sujets : "
                            + e.getStatusCode()
                            + " - "
                            + e.getResponseBodyAsString()
            );

        } catch (HttpServerErrorException e) {
            e.printStackTrace();
            throw new BadRequestException(
                    "Erreur interne du service sujets : "
                            + e.getStatusCode()
            );

        } catch (ResourceAccessException e) {
            e.printStackTrace();
            throw new BadRequestException("Impossible de contacter le service sujets");

        } catch (Exception e) {
            e.printStackTrace();
            throw new BadRequestException(
                    "Erreur lors de la récupération du sujet "
                            + id
                            + " : "
                            + e.getMessage()
            );
        }
    }
}