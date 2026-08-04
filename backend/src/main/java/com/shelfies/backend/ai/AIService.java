package com.shelfies.backend.ai;

import com.shelfies.backend.ai.dto.DetectRequestDTO;
import com.shelfies.backend.ai.dto.DetectResponseDTO;

public interface AIService {

    DetectResponseDTO detectProduct(DetectRequestDTO request);

}
