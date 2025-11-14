package com.tanlinh.shopease.services.impls;

import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.tanlinh.shopease.auth.dto.OrderResponse;
import com.tanlinh.shopease.auth.entities.User;
import com.tanlinh.shopease.dto.OrderDetails;
import com.tanlinh.shopease.dto.OrderItemDetail;
import com.tanlinh.shopease.dto.OrderRequest;
import com.tanlinh.shopease.entities.*;
import com.tanlinh.shopease.exceptions.ResourceNotFoundEx;
import com.tanlinh.shopease.repositories.OrderRepository;
import com.tanlinh.shopease.services.OrderService;
import com.tanlinh.shopease.services.PaymentIntentService;
import com.tanlinh.shopease.services.ProductService;
import jakarta.transaction.Transactional;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductService productService;

    @Autowired
    private PaymentIntentService paymentIntentService;

    @Transactional
    @Override
    public OrderResponse createOrder(OrderRequest orderRequest, Principal principal) throws Exception {
        User user = (User) userDetailsService.loadUserByUsername(principal.getName());
        Address address = user.getAddressList().stream()
                .filter(addr -> orderRequest.getAddressId().equals(addr.getId()))
                .findFirst()
                .orElseThrow(BadRequestException::new);

        Order order = Order.builder()
                .user(user)
                .address(address)
                .totalAmount(orderRequest.getTotalAmount())
                .orderDate(orderRequest.getOrderDate())
                .discount(orderRequest.getDiscount())
                .expectedDeliveryDate(orderRequest.getExpectedDeliveryDate())
                .paymentMethod(orderRequest.getPaymentMethod())
                .orderStatus(OrderStatus.PENDING)
                .build();

        List<OrderItem> orderItems = orderRequest.getOrderItemRequests().stream()
                .map(itemReq -> {
                    try {
                        Product product = productService.fetchProductById(itemReq.getProductId());
                        return OrderItem.builder()
                                .product(product)
                                .productVariantId(itemReq.getProductVariantId())
                                .quantity(itemReq.getQuantity())
                                .itemPrice(product.getPrice())
                                .order(order)
                                .build();
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                }).collect(Collectors.toList());

        order.setOrderItemList(orderItems);

        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPaymentDate(new Date());
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(order.getPaymentMethod());
        payment.setPaymentStatus("COD".equalsIgnoreCase(order.getPaymentMethod()) ? PaymentStatus.PENDING : PaymentStatus.PENDING);
        order.setPayment(payment);

        Order savedOrder = orderRepository.save(order);

        OrderResponse orderResponse = new OrderResponse();
        orderResponse.setOrderId(savedOrder.getId());
        orderResponse.setPaymentMethod(savedOrder.getPaymentMethod());

        if ("CARD".equalsIgnoreCase(order.getPaymentMethod())) {
            orderResponse.setCredentials(paymentIntentService.createPaymentIntent(savedOrder));
        }

        return orderResponse;
    }

    @Override
    public Map<String, String> updateStatus(String paymentIntentId, String status) {
        try {
            PaymentIntent paymentIntent = PaymentIntent.retrieve(paymentIntentId);
            if (paymentIntent == null || !"succeeded".equals(paymentIntent.getStatus())) {
                throw new IllegalArgumentException("Invalid PaymentIntent or payment not successful");
            }

            String orderId = paymentIntent.getMetadata().get("orderId");
            if (orderId == null) {
                throw new IllegalArgumentException("Order ID not found in PaymentIntent metadata");
            }

            Order order = orderRepository.findById(UUID.fromString(orderId))
                    .orElseThrow(() -> new ResourceNotFoundEx("Order not found with id: " + orderId));

            Payment payment = order.getPayment();
            payment.setPaymentStatus(PaymentStatus.COMPLETED);
            payment.setPaymentMethod(paymentIntent.getPaymentMethod());
            order.setPaymentMethod(paymentIntent.getPaymentMethod());
            order.setOrderStatus(OrderStatus.IN_PROGRESS);
            order.setPayment(payment);

            Order savedOrder = orderRepository.save(order);

            Map<String, String> map = new HashMap<>();
            map.put("orderId", savedOrder.getId().toString());
            return map;
        } catch (StripeException e) {
            throw new RuntimeException("Failed to retrieve PaymentIntent: " + e.getMessage());
        }
    }

    @Override
    public Page<OrderDetails> getOrdersByUser(String username, Pageable pageable) {
        User user = (User) userDetailsService.loadUserByUsername(username);
        Page<Order> orders = orderRepository.findByUser(user, pageable);
        return orders.map(this::convertToOrderDetails);
    }

    @Transactional
    @Override
    public void cancelOrder(UUID id, Principal principal) throws Exception {
        User user = (User) userDetailsService.loadUserByUsername(principal.getName());
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundEx("Order not found with id: " + id));

        if (!order.getUser().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Order does not belong to user");
        }

        if (order.getOrderStatus() == OrderStatus.CANCELLED || order.getOrderStatus() == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Order cannot be cancelled in current status: " + order.getOrderStatus());
        }

        order.setOrderStatus(OrderStatus.CANCELLED);

        if ("CARD".equalsIgnoreCase(order.getPaymentMethod()) && order.getPayment().getPaymentStatus() == PaymentStatus.COMPLETED) {
            try {
                String paymentIntentId = PaymentIntent.retrieve(order.getPayment().getPaymentMethod()).getId();
                paymentIntentService.refundPayment(paymentIntentId);
                order.getPayment().setPaymentStatus(PaymentStatus.FAILED);
            } catch (StripeException e) {
                throw new RuntimeException("Failed to refund payment: " + e.getMessage());
            }
        }

        orderRepository.save(order);
    }

    @Override
    public OrderDetails getOrderById(UUID id, Principal principal) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        if (principal == null || !isAuthorized(principal, order)) {
            throw new SecurityException("Unauthorized access to order");
        }

        return convertToOrderDetails(order);
    }

    @Transactional
    @Override
    public OrderDetails updateOrderStatus(UUID id, String status, Principal principal) {
        if (principal == null || !isAuthorized(principal, orderRepository.findById(id).orElse(null))) {
            throw new SecurityException("Unauthorized access to order");
        }

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        try {
            order.setOrderStatus(OrderStatus.valueOf(status));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid order status: " + status);
        }

        Order savedOrder = orderRepository.save(order);
        return convertToOrderDetails(savedOrder);
    }

    @Override
    public Page<OrderDetails> getAllOrders(Pageable pageable) {
        Page<Order> orders = orderRepository.findAll(pageable);
        return orders.map(this::convertToOrderDetails);
    }

    // ✅ Method mới để VNPAY hoặc các thanh toán khác dùng UUID
    @Override
    @Transactional
    public OrderDetails updatePaymentStatus(UUID orderId, String status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundEx("Order not found with id: " + orderId));

        try {
            order.setOrderStatus(OrderStatus.valueOf(status));
            if (order.getPayment() != null) {
                order.getPayment().setPaymentStatus(PaymentStatus.COMPLETED);
            }
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid order status: " + status);
        }

        Order savedOrder = orderRepository.save(order);
        return convertToOrderDetails(savedOrder);
    }

    private boolean isAuthorized(Principal principal, Order order) {
        // Logic kiểm tra quyền admin hoặc chủ đơn hàng
        return true; // tạm thời
    }

    private OrderDetails convertToOrderDetails(Order order) {
        OrderDetails details = new OrderDetails();
        details.setId(order.getId());
        details.setOrderDate(order.getOrderDate());
        details.setAddress(order.getAddress());
        details.setTotalAmount(order.getTotalAmount());
        details.setOrderStatus(order.getOrderStatus());
        details.setShipmentNumber(order.getShipmentTrackingNumber());
        details.setExpectedDeliveryDate(order.getExpectedDeliveryDate());
        details.setOrderItemList(order.getOrderItemList() != null
                ? order.getOrderItemList().stream()
                .map(this::convertToOrderItemDetail)
                .collect(Collectors.toList())
                : null);
        return details;
    }

    private OrderItemDetail convertToOrderItemDetail(OrderItem orderItem) {
        OrderItemDetail detail = new OrderItemDetail();
        detail.setId(orderItem.getId());
        detail.setProduct(orderItem.getProduct());
        detail.setProductVariantId(orderItem.getProductVariantId());
        detail.setQuantity(orderItem.getQuantity());
        detail.setItemPrice(orderItem.getItemPrice());
        return detail;
    }
}
