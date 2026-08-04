package com.shelfies.backend.ai;

import com.shelfies.backend.ai.dto.DetectRequestDTO;
import com.shelfies.backend.ai.dto.DetectResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class AIServiceImpl implements AIService {

    private final RestTemplate restTemplate;

    @Value("${ai.service.url}")
    private String aiServiceUrl;

    @Override
    public DetectResponseDTO detectProduct(DetectRequestDTO request) {

        ResponseEntity<DetectResponseDTO> response =
                restTemplate.postForEntity(
                        aiServiceUrl,
                        request,
                        DetectResponseDTO.class
                );

        return response.getBody();

    }
}