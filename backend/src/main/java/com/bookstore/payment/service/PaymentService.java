package com.bookstore.payment.service;

import com.bookstore.payment.dto.PayRequest;
import com.bookstore.payment.dto.PayResponse;

public interface PaymentService {

    PayResponse createPayment(PayRequest request);

    String handleNotify(String paymentMethod, String notifyData);

    boolean verifySignature(String paymentMethod, Object params);
}
