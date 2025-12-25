package com.example.Bgremover.Service;

import com.razorpay.Order;
import com.razorpay.RazorpayException;
import org.springframework.stereotype.Service;

import java.util.Map;


public interface RazorpayService {
    Order createOrder( double amount,String currency) throws RazorpayException;
    Map<String,Object> verifyPayment(String orderId) throws RazorpayException;
}
