package com.shelfies.backend.product;

import com.shelfies.backend.product.dto.ProductNameResponseDTO;
import com.shelfies.backend.product.dto.ProductResponseDTO;
import com.shelfies.backend.product.dto.ProductUpdateDTO;
import org.springframework.stereotype.Service;

import java.util.List;

public interface ProductService {

    //All products, optionally filtered by category and/or a name search (null = no filter)
    List<ProductResponseDTO> getAllProducts(String category, String search);

    //One product by its id
    ProductResponseDTO getProductById(Long id);

    //Manually sets a product's stock count
    ProductResponseDTO updateProduct(Long id, ProductUpdateDTO dto);

    //Deletes a product together with its scan history
    void deleteProduct(Long id);

    //Finds a product by its exact name
    ProductNameResponseDTO findByName(String name);

    //Adds 1 to the products count, or creates it with count 1 if its new
    Product addOrIncrementProduct(String name, String category, Integer classId);
}
