package com.portfolio.demo.product.service;

import com.portfolio.demo.common.dto.ProductDTO;
import com.portfolio.demo.product.domain.Product;
import com.portfolio.demo.product.repository.ProductRepository;
import com.portfolio.demo.product.web.ProductRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductService service;

    @Test
    void findByIdReturnsMappedDto() {
        Product product = new Product("Keyboard", "Mechanical", new BigDecimal("49.99"), 10);
        when(repository.findById(1L)).thenReturn(Optional.of(product));

        ProductDTO dto = service.findById(1L);

        assertThat(dto.name()).isEqualTo("Keyboard");
        assertThat(dto.price()).isEqualByComparingTo("49.99");
        assertThat(dto.stockQuantity()).isEqualTo(10);
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(99L))
                .isInstanceOf(ProductNotFoundException.class);
    }

    @Test
    void createPersistsAndReturnsDto() {
        when(repository.save(any(Product.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        ProductDTO dto = service.create(new ProductRequest(
                "Mouse", "Wireless", new BigDecimal("19.99"), 5));

        assertThat(dto.name()).isEqualTo("Mouse");
        assertThat(dto.stockQuantity()).isEqualTo(5);
    }
}
