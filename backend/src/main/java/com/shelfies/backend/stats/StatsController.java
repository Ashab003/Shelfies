package com.shelfies.backend.stats;

import com.shelfies.backend.stats.dto.StatsResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
public class StatsController {

    private final StatsService statsService;

    //numbers for the dashboard
    @GetMapping
    public ResponseEntity<StatsResponseDTO> getStats() {
        return ResponseEntity.ok(statsService.getStats());
    }
}
