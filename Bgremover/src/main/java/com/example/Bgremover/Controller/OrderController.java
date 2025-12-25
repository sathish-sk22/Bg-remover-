package com.example.Bgremover.Controller;

import com.example.Bgremover.Entities.RazorOrderDto;
import com.example.Bgremover.Entities.RemoveBgResponse;
import com.example.Bgremover.Service.OrderRazorService;
import com.example.Bgremover.Service.RazorpayService;
import com.razorpay.Order;
import com.razorpay.RazorpayException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderRazorService orderRazorService;
    private final RazorpayService razorpayService;

    @PostMapping
    public ResponseEntity<?> createOrder(@RequestParam String planId, Authentication authentication) {
        // ✅ Check authentication safely
        if (authentication == null || authentication.getName() == null || authentication.getName().isEmpty()) {
            RemoveBgResponse response = RemoveBgResponse.builder()
                    .status(HttpStatus.FORBIDDEN)
                    .data("User not authenticated")
                    .success(false)
                    .build();
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        try {

            Order order = orderRazorService.createOrder(planId, authentication.getName());
            RazorOrderDto responseDto = convertToDto(order);

            RemoveBgResponse response = RemoveBgResponse.builder()
                    .success(true)
                    .status(HttpStatus.CREATED)
                    .data(responseDto)
                    .build();

            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (RazorpayException e) {
            RemoveBgResponse response = RemoveBgResponse.builder()
                    .success(false)
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .data("Failed to create Razorpay order: " + e.getMessage())
                    .build();

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    private RazorOrderDto convertToDto(Order order) {
        return RazorOrderDto.builder()
                .id(order.get("id"))
                .entity(order.get("entity"))
                .amount(order.get("amount"))
                .currency(order.get("currency"))
                .created_at(order.get("created_at"))
                .receipt(order.get("receipt"))
                .build();
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyOrder(@RequestBody Map<String,Object> request) throws RazorpayException{

        try{
            String razpayOrderId=request.get("razorpay_order_id").toString();
            Map<String,Object> returnValue=razorpayService.verifyPayment(razpayOrderId);
            return ResponseEntity.ok(returnValue);
        }catch(RazorpayException e){
            Map<String,Object>errorResponse=new HashMap<>();
            errorResponse.put("success",false);
            errorResponse.put("message",e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);

        }
    }
}
