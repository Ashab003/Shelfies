package com.shelfies.backend.history;

import com.shelfies.backend.history.dto.ScanHistoryResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/history")
@RequiredArgsConstructor
public class ScanHistoryController {

    private final ScanHistoryService scanHistoryService;

    //latest scans, newest first
    @GetMapping
    public ResponseEntity<List<ScanHistoryResponseDTO>> getHistory(@RequestParam(defaultValue = "50") int limit, @RequestParam(required = false) Long productId) {

        //keep limit in an understandable range so nobody asks for a million rows
        int safeLimit = Math.max(1, Math.min(limit, 500));

        return ResponseEntity.ok(scanHistoryService.getHistory(safeLimit, productId));
    }
}
