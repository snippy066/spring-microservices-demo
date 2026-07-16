package com.portfolio.demo.product.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.demo.common.dto.ProductDTO;
import com.portfolio.demo.product.service.ProductNotFoundException;
import com.portfolio.demo.product.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ProductService service;

    @Test
    void getReturnsProduct() throws Exception {
        when(service.findById(1L)).thenReturn(
                new ProductDTO(1L, "Keyboard", "Mechanical", new BigDecimal("49.99"), 10));

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Keyboard"))
                .andExpect(jsonPath("$.stockQuantity").value(10));
    }

    @Test
    void getMissingReturns404() throws Exception {
        when(service.findById(99L)).thenThrow(new ProductNotFoundException(99L));

        mockMvc.perform(get("/api/products/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createReturns201() throws Exception {
        ProductRequest request = new ProductRequest("Mouse", "Wireless", new BigDecimal("19.99"), 5);
        when(service.create(any())).thenReturn(
                new ProductDTO(2L, "Mouse", "Wireless", new BigDecimal("19.99"), 5));

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(2));
    }

    @Test
    void createWithInvalidBodyReturns400() throws Exception {
        ProductRequest invalid = new ProductRequest("", null, new BigDecimal("-1"), null);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest());
    }
}
