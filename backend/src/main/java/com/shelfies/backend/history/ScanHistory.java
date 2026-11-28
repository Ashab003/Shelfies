package com.shelfies.backend.history;

import com.shelfies.backend.product.Product;
import com.shelfies.backend.user.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "SCAN_HISTORY")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ScanHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SCAN_ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PRODUCT_ID", nullable = false)
    private Product product;

    @ManyToOne(fetch = FetchType.LAZY)
    //new scans always have a user. Stays nullable because
    //deleting a user keeps their old scans and sets USER_ID to null (UserService.deleteUser)
    @JoinColumn(name = "USER_ID")
    private User user;

    @Column(name = "CONFIDENCE", nullable = false)
    private Double confidence;

    @Column(name = "SCANNED_AT", nullable = false)
    private LocalDateTime scannedAt;

    @PrePersist
    protected void onCreate() {
        scannedAt = LocalDateTime.now();
    }
}