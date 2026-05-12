package com.uasz.gestion_encadrement_service.client;

import com.uasz.gestion_encadrement_service.dto.SujetResponse;
import com.uasz.gestion_encadrement_service.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class SujetClient {

    private final RestTemplate restTemplate;

    @Value("${services.sujets.url}")
    private String sujetServiceUrl;

    public SujetResponse getSujet(Long id, String token) {
        try {
            HttpHeaders headers = new HttpHeaders();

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

            if (response.getBody() == null) {
                throw new BadRequestException("Sujet introuvable");
            }

            return response.getBody();

        } catch (Exception e) {
            throw new BadRequestException("Impossible de récupérer le sujet : " + id);
        }
    }
}