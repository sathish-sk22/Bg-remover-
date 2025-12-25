package com.example.Bgremover.Service;

import com.example.Bgremover.Entities.OrderEntity;
import com.example.Bgremover.Entities.UserDto;
import com.example.Bgremover.Entities.repository.OrderRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RazorServiceImple implements RazorpayService {

    @Value("${razorpay.keyId}")
    private String razorpayKeyId;
    @Value("${razorpay.keySecret}")
    private String razorpayKeySecret;
    private final OrderRepository orderRepository;
    private final UserService userService;

    @Override
    public Order createOrder( double amount,String currency) throws RazorpayException {
        try{
            RazorpayClient razorpayClient=new RazorpayClient(razorpayKeyId,razorpayKeySecret);
            JSONObject orderRequest=new JSONObject();
            orderRequest.put("amount",amount*100);
            orderRequest.put("currency",currency);
            orderRequest.put("receipt","order_receipt"+System.currentTimeMillis());
            orderRequest.put("payment_capture",1);

           return razorpayClient.orders.create(orderRequest);

        }catch(RazorpayException e){
            e.printStackTrace();
            throw new RazorpayException("razorpay error"+e.getMessage());

        }




    }

    @Override
    public Map<String, Object> verifyPayment(String orderId) throws RazorpayException {

            Map<String,Object> returnValue=new HashMap<>();
            try{
                RazorpayClient razorpayClient=new RazorpayClient(razorpayKeyId,razorpayKeySecret);
                Order orderInfo= razorpayClient.orders.fetch(orderId);
                if(orderInfo.get("status").toString().equalsIgnoreCase("paid")){


                 OrderEntity existOrder= orderRepository.findByOrderId(orderId).orElseThrow(() -> new RuntimeException("Order not found" + orderId));
                 if(existOrder.getPayment()){
                     returnValue.put("message","payment failed");
                     return returnValue;

                 }

               UserDto userDto=  userService.getClerkUserId(existOrder.getClerkId());
                 userDto.setCredits(userDto.getCredits()+ existOrder.getCredits());
                 userService.saveUser(userDto);
                 existOrder.setPayment(true);
                 orderRepository.save(existOrder);
                 returnValue.put("success",true);
                 returnValue.put("message","credits Added");
                 return returnValue;
                }
            }catch(RazorpayException e){
                e.printStackTrace();
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Error");
            }
            return returnValue;



    }
}
