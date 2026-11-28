package com.shelfies.backend.ai;

import com.shelfies.backend.ai.dto.DetectRequestDTO;
import com.shelfies.backend.product.dto.ScanProductResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AIController {

    private final AIService aiService;

    // Scans an image (base64) and returns the detected product with its updated count
    @PostMapping("/detect")
    public ResponseEntity<ScanProductResponseDTO> detectProduct(
            @Valid @RequestBody DetectRequestDTO request) {

        return ResponseEntity.ok(aiService.detectProduct(request));

    }

}
