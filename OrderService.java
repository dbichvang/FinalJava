package com.tanlinh.shopease.services;

import com.tanlinh.shopease.auth.dto.OrderResponse;
import com.tanlinh.shopease.dto.OrderDetails;
import com.tanlinh.shopease.dto.OrderRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface OrderService {
    OrderResponse createOrder(OrderRequest orderRequest, Principal principal) throws Exception;

    Map<String, String> updateStatus(String paymentIntentId, String status);

    Page<OrderDetails> getOrdersByUser(String username, Pageable pageable);

    void cancelOrder(UUID id, Principal principal) throws Exception;

    OrderDetails getOrderById(UUID id, Principal principal);

    OrderDetails updateOrderStatus(UUID id, String status, Principal principal);
    Page<OrderDetails> getAllOrders(Pageable pageable);
    OrderDetails updatePaymentStatus(UUID orderId, String status);

}
