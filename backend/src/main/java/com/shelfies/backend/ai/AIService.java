package com.shelfies.backend.ai;

import com.shelfies.backend.ai.dto.DetectRequestDTO;
import com.shelfies.backend.product.dto.ScanProductResponseDTO;

public interface AIService {

    // Detects the product in the image and updates the inventory
    ScanProductResponseDTO detectProduct(DetectRequestDTO request);

}
