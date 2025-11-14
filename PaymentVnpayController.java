package com.tanlinh.shopease.payment;

import com.tanlinh.shopease.auth.dto.OrderResponse;
import com.tanlinh.shopease.dto.OrderRequest;
import com.tanlinh.shopease.services.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/payment")
public class PaymentVnpayController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private VnpayService vnpayService;

    @PostMapping("/vnpay")
    public ResponseEntity<?> payWithVnpay(@RequestBody OrderRequest orderRequest, Principal principal) {
        try {
            System.out.println("[VNPAY] Received OrderRequest: " + orderRequest);

            // Tạo order
            OrderResponse orderResponse = orderService.createOrder(orderRequest, principal);
            System.out.println("[VNPAY] OrderResponse created: " + orderResponse);

            UUID orderId = orderResponse.getOrderId();
            System.out.println("[VNPAY] OrderId(UUID): " + orderId);

            // Tạo URL thanh toán
            String vnpayUrl = vnpayService.generatePaymentUrl(orderId, orderRequest.getTotalAmount());
            System.out.println("[VNPAY] Generated URL: " + vnpayUrl);

            Map<String, Object> response = new HashMap<>();
            response.put("orderId", orderId);
            response.put("vnpayUrl", vnpayUrl);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Failed to initiate VNPAY payment: " + e.getMessage());
        }
    }

    @GetMapping("/vnpay-return")
    public ResponseEntity<?> vnpayReturn(@RequestParam Map<String, String> params) {
        try {
            System.out.println("[VNPAY RETURN] Params: " + params);

            UUID orderId = UUID.fromString(params.get("vnp_TxnRef"));
            String responseCode = params.get("vnp_ResponseCode");

            System.out.println("[VNPAY RETURN] OrderId: " + orderId + ", ResponseCode: " + responseCode);

            orderService.updateOrderStatus(orderId, responseCode, null); // dùng updateOrderStatus của OrderService

            return ResponseEntity.ok("Payment processed successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("VNPAY return error: " + e.getMessage());
        }
    }
}
