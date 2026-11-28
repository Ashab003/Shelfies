package com.shelfies.backend.ai;

import com.shelfies.backend.ai.dto.DetectRequestDTO;
import com.shelfies.backend.ai.dto.DetectResponseDTO;
import com.shelfies.backend.exception.AIServiceException;
import com.shelfies.backend.exception.NoProductDetectedException;
import com.shelfies.backend.history.ScanHistoryService;
import com.shelfies.backend.product.Product;
import com.shelfies.backend.product.ProductService;
import com.shelfies.backend.product.dto.ScanProductResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class AIServiceImpl implements AIService {

    private final RestTemplate restTemplate;
    private final ProductService productService;
    private final ScanHistoryService scanHistoryService;

    @Value("${ai.service.url}")
    private String aiServiceUrl;

    //Sends the image to Python, then adds the product to inventory and saves the scan
    @Override
    @Transactional
    public ScanProductResponseDTO detectProduct(DetectRequestDTO request) {

        DetectResponseDTO detection = callPythonService(request);

        Product product = productService.addOrIncrementProduct(
                detection.getProductName(),
                detection.getCategory(),
                detection.getClassId()
        );

        scanHistoryService.saveScan(product, detection.getConfidence());

        return ScanProductResponseDTO.builder()
                .success(true)
                .productId(product.getId())
                .productName(product.getName())
                .category(product.getCategory())
                .confidence(detection.getConfidence())
                .currentCount(product.getCount())
                .build();
    }

    //Calls the Python AI service and turns its errors into our own exceptions
    private DetectResponseDTO callPythonService(DetectRequestDTO request) {
        try {
            DetectResponseDTO detection =
                    restTemplate.postForObject(aiServiceUrl, request, DetectResponseDTO.class);

            if (detection == null || detection.getProductName() == null) {
                throw new AIServiceException("AI service returned an empty response");
            }
            return detection;

        } catch (HttpClientErrorException e) {
            // Python returns 400 when it finds nothing in the image
            throw new NoProductDetectedException("No product detected in the image");
        } catch (HttpServerErrorException e) {
            // Python crashed while processing the image
            throw new AIServiceException("AI service failed to process the image");
        } catch (ResourceAccessException e) {
            // Python service is not running or not reachable
            throw new AIServiceException("AI service is not reachable at " + aiServiceUrl);
        }
    }
}
