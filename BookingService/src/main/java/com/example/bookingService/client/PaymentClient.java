package com.example.bookingService.client;

import com.example.bookingService.dto.ProductRequest;
import com.example.bookingService.dto.StripeResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "PAYMENTSERVICE")
public interface PaymentClient {


    @PostMapping("/product/v1/checkout")
    public StripeResponse checkoutProducts(@RequestBody ProductRequest productRequest) ;



}
