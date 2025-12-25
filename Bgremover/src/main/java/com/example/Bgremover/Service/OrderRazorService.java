package com.example.Bgremover.Service;

import com.razorpay.Order;
import com.razorpay.RazorpayException;

import java.util.Map;

public interface OrderRazorService {

   Order createOrder(String planId, String clerkId) throws RazorpayException;

}
