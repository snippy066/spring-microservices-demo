package com.portfolio.demo.order.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.portfolio.demo.order.domain.Order;
import com.portfolio.demo.order.domain.OrderItem;
import com.portfolio.demo.order.service.OrderService;
import com.portfolio.demo.order.service.ProductUnavailableException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private OrderService service;

    private String body(long productId, int qty) throws Exception {
        var req = new CreateOrderRequest("Ada Lovelace", "ada@example.com",
                List.of(new CreateOrderRequest.OrderLineRequest(productId, qty)));
        return objectMapper.writeValueAsString(req);
    }

    @Test
    void placeReturns201WithOrder() throws Exception {
        Order order = new Order("ORD-ABC123", "Ada Lovelace", "ada@example.com");
        order.addItem(new OrderItem(1L, "Keyboard", 2, new BigDecimal("50.00")));
        order.setTotalAmount(new BigDecimal("100.00"));
        when(service.placeOrder(any())).thenReturn(order);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(1L, 2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orderNumber").value("ORD-ABC123"))
                .andExpect(jsonPath("$.totalAmount").value(100.00))
                .andExpect(jsonPath("$.items[0].productName").value("Keyboard"));
    }

    @Test
    void placeReturns503WhenProductUnavailable() throws Exception {
        when(service.placeOrder(any())).thenThrow(new ProductUnavailableException(1L));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body(1L, 2)))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void placeWithNoItemsReturns400() throws Exception {
        String invalid = objectMapper.writeValueAsString(
                new CreateOrderRequest("Ada", "ada@example.com", List.of()));

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isBadRequest());
    }
}
