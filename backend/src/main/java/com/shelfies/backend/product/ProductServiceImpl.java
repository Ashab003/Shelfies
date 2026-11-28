package com.shelfies.backend.product;

import com.shelfies.backend.exception.ProductNotFoundException;
import com.shelfies.backend.product.dto.ProductNameResponseDTO;
import com.shelfies.backend.product.dto.ProductResponseDTO;
import com.shelfies.backend.product.dto.ProductUpdateDTO;
import com.shelfies.backend.history.ScanHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ScanHistoryRepository scanHistoryRepository;

    //Returns products filtered by category/search, newest updated first
    @Override
    public List<ProductResponseDTO> getAllProducts(String category, String search) {

        //treat empty strings like "not given" (e.g. /api/products?category=)
        String categoryFilter = (category == null || category.isBlank()) ? null : category;
        String searchFilter = (search == null || search.isBlank()) ? null : search.trim();

        return productRepository.searchProducts(categoryFilter, searchFilter)
                .stream()
                .map(this::mapToResponse)
                .toList();

    }

    //Returns one product or throws 404 if it doesn't exist
    @Override
    public ProductResponseDTO getProductById(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException("Product not found"));

        return mapToResponse(product);

    }

    //Sets the stock count of a product (manual correction from the Database page)
    @Override
    public ProductResponseDTO updateProduct(Long id, ProductUpdateDTO dto) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException("Product not found"));

        product.setCount(dto.getCount());

        productRepository.save(product);

        return mapToResponse(product);

    }

    //Deletes the product's scan history first (foreign key), then the product
    @Override
    @Transactional
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new ProductNotFoundException("Product not found"));

        scanHistoryRepository.deleteByProductId(id);
        productRepository.delete(product);

    }

    //Converts a Product entity into the DTO the frontend receives
    private ProductResponseDTO mapToResponse(Product product) {

        return ProductResponseDTO.builder()
                .productId(product.getId())
                .name(product.getName())
                .category(product.getCategory())
                .classId(product.getClassId())
                .count(product.getCount())
                .createdAt(product.getCreatedAt())
                .lastUpdated(product.getLastUpdated())
                .build();

    }

    //Finds a product by exact name or throws 404
    @Override
    public ProductNameResponseDTO findByName(String name) {

        Product product = productRepository.findByName(name)
                .orElseThrow(() -> new ProductNotFoundException("Product not found"));

        return new  ProductNameResponseDTO(product.getName())  ;
    }

    //Adds 1 to the product's count, or creates it with count 1 if it's new
    @Override
    public Product addOrIncrementProduct(String name, String category, Integer classId) {

        // a new product starts at 0, the +1 below makes it 1
        Product product = productRepository.findByName(name)
                .orElseGet(() -> Product.builder()
                        .name(name)
                        .category(category)
                        .classId(classId)
                        .count(0)
                        .build());

        product.setCount(product.getCount() + 1);

        return productRepository.save(product);
    }
}
