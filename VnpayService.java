package com.tanlinh.shopease.payment;

import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Service
public class VnpayService {

    // Thay thông tin merchant của bạn
    private final String vnp_TmnCode = "YOUR_TMN_CODE";
    private final String vnp_HashSecret = "YOUR_HASH_SECRET";
    private final String vnp_Url = "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html";
    private final String vnp_ReturnUrl = "http://localhost:8080/api/payment/vnpay-return";

    public String generatePaymentUrl(UUID orderId, Double amount) {
        try {
            System.out.println("[VNPAY SERVICE] Generating URL for orderId: " + orderId + ", amount: " + amount);

            String vnp_OrderInfo = "Payment for order " + orderId;
            String vnp_TxnRef = orderId.toString(); // dùng UUID làm reference
            String vnp_Amount = String.valueOf(Math.round(amount * 100)); // VNPAY dùng đơn vị: cents
            String vnp_Command = "pay";
            String vnp_CurrCode = "VND";

            StringBuilder url = new StringBuilder(vnp_Url);
            url.append("?vnp_Version=2.1.0")
               .append("&vnp_TmnCode=").append(vnp_TmnCode)
               .append("&vnp_Amount=").append(vnp_Amount)
               .append("&vnp_Command=").append(vnp_Command)
               .append("&vnp_CreateDate=").append(System.currentTimeMillis())
               .append("&vnp_CurrCode=").append(vnp_CurrCode)
               .append("&vnp_TxnRef=").append(vnp_TxnRef)
               .append("&vnp_OrderInfo=").append(URLEncoder.encode(vnp_OrderInfo, StandardCharsets.UTF_8))
               .append("&vnp_ReturnUrl=").append(URLEncoder.encode(vnp_ReturnUrl, StandardCharsets.UTF_8));

            // TODO: Thêm hash để bảo mật nếu cần (vnp_SecureHash)

            String paymentUrl = url.toString();
            System.out.println("[VNPAY SERVICE] Payment URL: " + paymentUrl);
            return paymentUrl;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
