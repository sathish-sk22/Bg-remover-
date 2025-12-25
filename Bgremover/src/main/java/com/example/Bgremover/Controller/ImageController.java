package com.example.Bgremover.Controller;

import com.example.Bgremover.Entities.RemoveBgResponse;
import com.example.Bgremover.Entities.UserDto;
import com.example.Bgremover.Service.RemoveBgservice;
import com.example.Bgremover.Service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/images")
@RequiredArgsConstructor
public class ImageController {
    private final RemoveBgservice removeBgservice;
    private final UserService service;

    @PostMapping("/remove-background")
    public ResponseEntity<?> removeBackground(@RequestParam("file")MultipartFile file, Authentication authentication){
        RemoveBgResponse response=null;
        Map<String,Object> responseMap=new HashMap<>();

        try{
            if(authentication.getName().isEmpty() || authentication.getName()==null){
                RemoveBgResponse.builder()
                        .status(HttpStatus.FORBIDDEN)
                        .data("response not allowed")
                        .success(false)
                        .build();
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);

            }
            UserDto user=service.getClerkUserId(authentication.getName());

            if(user.getCredits()==0){
                responseMap.put("message","No credit");
                RemoveBgResponse.builder()
                        .status(HttpStatus.BAD_REQUEST)
                        .data(responseMap)
                        .success(false)
                        .build();
                return ResponseEntity.ok(response);
            }

           byte[] imageBytes= removeBgservice.removeBackground(file);
           String base64Image= Base64.getEncoder().encodeToString(imageBytes);

           user.setCredits(user.getCredits()-1);

           service.saveUser(user);

           return ResponseEntity.ok()
                   .contentType(MediaType.TEXT_PLAIN)
                   .body(base64Image);


        } catch (Exception e) {
            RemoveBgResponse.builder()
                    .status(HttpStatus.FORBIDDEN)
                    .data("response not allowed")
                    .success(false)
                    .build();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }


    }
}
