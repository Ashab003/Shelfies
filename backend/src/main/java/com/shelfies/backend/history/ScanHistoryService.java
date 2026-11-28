package com.shelfies.backend.history;

import com.shelfies.backend.history.dto.ScanHistoryResponseDTO;
import com.shelfies.backend.product.Product;
import com.shelfies.backend.user.User;
import com.shelfies.backend.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ScanHistoryService {

    private final ScanHistoryRepository scanHistoryRepository;
    private final UserRepository userRepository;

    //Saves one scan record, linked to the logged-in user if there is one
    public void saveScan(Product product, Double confidence) {
        ScanHistory scan = ScanHistory.builder()
                .product(product)
                .user(getLoggedInUserOrNull())
                .confidence(confidence)
                .build();

        scanHistoryRepository.save(scan);
    }

    //Returns the latest scans (all products, or only one product if productId is given)
    //readOnly transaction keeps the DB session open so the LAZY product/user can be read while mapping
    @Transactional(readOnly = true)
    public List<ScanHistoryResponseDTO> getHistory(int limit, Long productId) {

        Pageable firstN = PageRequest.of(0, limit);

        List<ScanHistory> scans = (productId == null)
                ? scanHistoryRepository.findAllByOrderByScannedAtDesc(firstN)
                : scanHistoryRepository.findByProductIdOrderByScannedAtDesc(productId, firstN);

        return scans.stream()
                .map(this::mapToResponse)
                .toList();
    }

    //Converts a ScanHistory entity into the DTO the frontend receives
    private ScanHistoryResponseDTO mapToResponse(ScanHistory scan) {
        return ScanHistoryResponseDTO.builder()
                .id(scan.getId())
                .productId(scan.getProduct().getId())
                .productName(scan.getProduct().getName())
                .confidence(scan.getConfidence())
                .scannedBy(scan.getUser() != null ? scan.getUser().getUsername() : null)
                .scannedAt(scan.getScannedAt())
                .build();
    }

    //Returns the logged-in user, or null when the request came without a valid JWT
    private User getLoggedInUserOrNull() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || auth instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return userRepository.findByUsername(auth.getName()).orElse(null);
    }
}
