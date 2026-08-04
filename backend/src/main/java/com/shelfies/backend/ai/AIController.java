package com.shelfies.backend.ai;

import com.shelfies.backend.ai.dto.DetectRequestDTO;
import com.shelfies.backend.ai.dto.DetectResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AIController {

    private final AIService aiService;

    @PostMapping("/detect")
    public ResponseEntity<DetectResponseDTO> detectProduct(
            @Valid @RequestBody DetectRequestDTO request) {

        return ResponseEntity.ok(aiService.detectProduct(request));

    }

}