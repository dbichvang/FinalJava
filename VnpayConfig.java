package com.tanlinh.shopease.payment;

public class VnpayConfig {
    public static final String VNP_URL = "https://sandbox.vnpayment.vn/paymentv2/vpcpay.html";
    public static final String VNP_RETURNURL = "http://localhost:8080/api/payment/vnpay/return";
    public static final String VNP_TMN_CODE = "P50CNAEB"; // lấy từ VNPay
    public static final String VNP_HASH_SECRET = "FP097S2HKVN6YHNYV9H4E7DQBMW9JHDR";
}
