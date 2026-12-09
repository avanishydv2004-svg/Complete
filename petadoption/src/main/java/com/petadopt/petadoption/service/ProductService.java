package com.petadopt.petadoption.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.petadopt.petadoption.dto.ProductRequest;
import com.petadopt.petadoption.entity.Product;
import com.petadopt.petadoption.exception.ResourceNotFoundException;
import com.petadopt.petadoption.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll(Sort.by("id"));
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + id));
    }

    public Product createProduct(ProductRequest request) {

        Long nextId = productRepository.findTopByOrderByIdDesc()
                .map(product -> product.getId() + 1)
                .orElse(200001L);

        Product product = new Product();
        product.setId(nextId);
        applyRequest(product, request);

        return productRepository.save(product);
    }

    public Product updateProduct(Long id, ProductRequest request) {

        Product product = getProductById(id);
        applyRequest(product, request);

        return productRepository.save(product);
    }

    public void deleteProduct(Long id) {

        Product product = getProductById(id);
        productRepository.delete(product);
    }

    private void applyRequest(Product product, ProductRequest request) {
        product.setName(request.getName());
        product.setCategory(request.getCategory());
        product.setBrand(request.getBrand());
        product.setFee(request.getFee());
        product.setImage(request.getImage());
        product.setDescription(request.getDescription());
        product.setStock(request.getStock());
        product.setStatus(request.getStatus());
    }
}