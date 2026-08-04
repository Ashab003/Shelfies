package com.shelfies.backend.product;

import com.shelfies.backend.exception.ProductNotFoundException;
import com.shelfies.backend.product.dto.ProductNameResponseDTO;
import com.shelfies.backend.product.dto.ProductResponseDTO;
import com.shelfies.backend.product.dto.ProductUpdateDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    public List<ProductResponseDTO> getAllProducts() {

        return productRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();

    }

    @Override
    public ProductResponseDTO getProductById(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException("Product not found"));

        return mapToResponse(product);

    }

    @Override
    public ProductResponseDTO updateProduct(Long id, ProductUpdateDTO dto) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException("Product not found"));

        product.setCount(dto.getCount());

        productRepository.save(product);

        return mapToResponse(product);

    }

    @Override
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException("Product not found"));

        productRepository.delete(product);

    }

    private ProductResponseDTO mapToResponse(Product product) {

        return ProductResponseDTO.builder()
                .productId(product.getId())
                .name(product.getName())
                .category(product.getCategory())
                .classId(product.getClassId())
                .count(product.getCount())
                .build();

    }

    @Override
    public ProductNameResponseDTO findByName(String name) {

        Product product = productRepository.findByName(name)
                .orElseThrow(() -> new ProductNotFoundException("Product not found"));

        return new  ProductNameResponseDTO(product.getName())  ;
    }
}
