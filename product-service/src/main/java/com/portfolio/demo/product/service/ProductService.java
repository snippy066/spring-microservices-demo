package com.portfolio.demo.product.service;

import com.portfolio.demo.common.dto.ProductDTO;
import com.portfolio.demo.product.domain.Product;
import com.portfolio.demo.product.repository.ProductRepository;
import com.portfolio.demo.product.web.ProductRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<ProductDTO> findAll() {
        return repository.findAll().stream().map(ProductService::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ProductDTO findById(Long id) {
        return repository.findById(id)
                .map(ProductService::toDto)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public ProductDTO create(ProductRequest request) {
        Product product = new Product(request.name(), request.description(),
                request.price(), request.stockQuantity());
        return toDto(repository.save(product));
    }

    public ProductDTO update(Long id, ProductRequest request) {
        Product product = repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        product.setName(request.name());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setStockQuantity(request.stockQuantity());
        return toDto(repository.save(product));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        repository.deleteById(id);
    }

    static ProductDTO toDto(Product product) {
        return new ProductDTO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStockQuantity());
    }
}
