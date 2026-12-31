package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Product;
import org.yearup.repository.ProductRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> search(Integer categoryId, BigDecimal minPrice, BigDecimal maxPrice, String subCategory) {
        // no featured filter here, that was what hid products (bug 1)
        List<Product> products = categoryId != null
                ? productRepository.findByCategoryId(categoryId)
                : productRepository.findAll();

        String cleanSubCategory = (subCategory == null || subCategory.isBlank()) ? null : subCategory.trim();

        return products.stream()
                .filter(p -> minPrice == null || p.getPrice().compareTo(minPrice) >= 0)
                .filter(p -> maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0)
                .filter(p -> cleanSubCategory == null || cleanSubCategory.equalsIgnoreCase(p.getSubCategory()))
                .toList();
    }

    public List<Product> listByCategoryId(int categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }

    public Product getById(int productId) {
        return productRepository.findById(productId).orElse(null);
    }

    public Product create(Product product) {
        product.setProductId(0);
        return productRepository.save(product);
    }

    public Product update(int productId, Product product) {
        // update the existing row so stock saves and no duplicate gets created (bug 2)
        Product existing = productRepository.findById(productId).orElseThrow();
        existing.setName(product.getName());
        existing.setPrice(product.getPrice());
        existing.setCategoryId(product.getCategoryId());
        existing.setDescription(product.getDescription());
        existing.setSubCategory(product.getSubCategory());
        existing.setFeatured(product.isFeatured());
        existing.setImageUrl(product.getImageUrl());
        existing.setStock(product.getStock());
        return productRepository.save(existing);
    }

    public void delete(int productId) {
        productRepository.deleteById(productId);
    }
}
