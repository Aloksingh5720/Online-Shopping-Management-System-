package com.Ecomerce.demo.Controller;

import com.razorpay.RazorpayClient;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/user/payment")
@PreAuthorize("hasRole('USER')")
public class PaymentController {

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    @PostMapping("/create")
    public ResponseEntity<String> createPaymentOrder() throws Exception {

        RazorpayClient client =
                new RazorpayClient(keyId, keySecret);

        JSONObject options = new JSONObject();
        options.put("amount", 50000 * 100); // paise
        options.put("currency", "INR");
        options.put("receipt", "demo_order_001");

        com.razorpay.Order order = client.orders.create(options);

        return ResponseEntity.ok(order.toString());
    }
}
