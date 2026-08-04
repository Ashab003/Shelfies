package com.shelfies.backend.product;

import com.shelfies.backend.product.dto.ProductNameResponseDTO;
import com.shelfies.backend.product.dto.ProductResponseDTO;
import com.shelfies.backend.product.dto.ProductUpdateDTO;
import org.springframework.stereotype.Service;

import java.util.List;

public interface ProductService {

    List<ProductResponseDTO> getAllProducts();

    ProductResponseDTO getProductById(Long id);

    ProductResponseDTO updateProduct(Long id, ProductUpdateDTO dto);

    void deleteProduct(Long id);

    ProductNameResponseDTO findByName(String name);
}
