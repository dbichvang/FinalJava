package com.tanlinh.shopease.controllers;

import com.tanlinh.shopease.auth.dto.OrderResponse;
import com.tanlinh.shopease.dto.OrderDetails;
import com.tanlinh.shopease.dto.OrderRequest;
import com.tanlinh.shopease.services.OrderService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/order")
@CrossOrigin
public class OrderController {


    @Autowired
    OrderService orderService;

    @PostMapping
    public ResponseEntity<?> createOrder(@RequestBody OrderRequest orderRequest, Principal principal) throws Exception {
        OrderResponse orderResponse = orderService.createOrder(orderRequest,principal);
            //return new ResponseEntity<>(order, HttpStatus.CREATED);

        return new ResponseEntity<>(orderResponse,HttpStatus.OK);
    }
    // Endpoint mới: Lấy đơn hàng theo ID
    @GetMapping("/{id}")
    public ResponseEntity<OrderDetails> getOrderById(
            @PathVariable UUID id,
            Principal principal) {
        try {
            OrderDetails order = orderService.getOrderById(id, principal);
            return new ResponseEntity<>(order, HttpStatus.OK);
        } catch (IllegalArgumentException e) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        } catch (SecurityException e) {
            return new ResponseEntity<>(null, HttpStatus.FORBIDDEN);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrderDetails> updateOrderStatus(
            @PathVariable UUID id,
            @RequestBody Map<String, String> request,
            Principal principal) {
        OrderDetails updatedOrder = orderService.updateOrderStatus(id, request.get("status"), principal);
        return new ResponseEntity<>(updatedOrder, HttpStatus.OK);
    }

    @PostMapping("/update-payment")
    public ResponseEntity<?> updatePaymentStatus(@RequestBody Map<String,String> request){
        Map<String,String> response = orderService.updateStatus(request.get("paymentIntent"),request.get("status"));
        return new ResponseEntity<>(response,HttpStatus.OK);
    }

    @PostMapping("/cancel/{id}")
    public ResponseEntity<Void> cancelOrder(@PathVariable UUID id, Principal principal) throws Exception {
        orderService.cancelOrder(id, principal);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping("/all")
    public ResponseEntity<Page<OrderDetails>> getAllOrders(@PageableDefault(size = 10, sort = "orderDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(orderService.getAllOrders(pageable));
    }

    @GetMapping("/user")
    public ResponseEntity<List<OrderDetails>> getOrderByUser(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "orderDate,desc") String[] sort,
            Principal principal,
            HttpServletResponse response) {

        Sort.Direction direction = Sort.Direction.fromString(sort[1]);
        Sort sortBy = Sort.by(direction, sort[0]);
        Pageable pageable = PageRequest.of(page, size, sortBy);

        Page<OrderDetails> orderPage = orderService.getOrdersByUser(principal.getName(), pageable);

        long start = orderPage.getPageable().getOffset();
        long end = start + orderPage.getNumberOfElements() - 1;
        long total = orderPage.getTotalElements();
        response.setHeader("Content-Range", String.format("items %d-%d/%d", start, end, total));

        return new ResponseEntity<>(orderPage.getContent(), HttpStatus.OK);
    }

}
