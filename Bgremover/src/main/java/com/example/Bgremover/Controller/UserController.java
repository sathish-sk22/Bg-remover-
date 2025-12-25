package com.example.Bgremover.Controller;

import com.example.Bgremover.Entities.RemoveBgResponse;
import com.example.Bgremover.Entities.UserDto;
import com.example.Bgremover.Service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.neo4j.Neo4jProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin
public class UserController {
    private final UserService service;

    @PostMapping
    public RemoveBgResponse saveOrCreateUser(@RequestBody UserDto userDto, Authentication authentication){
       try{
           if(!authentication.getName().equals(userDto.getClerkId())){
                RemoveBgResponse.builder()
                        .success(false)
                        .data("User Unauthorized")
                        .status(HttpStatus.UNAUTHORIZED)
                        .build();
           }
           UserDto user=service.saveUser(userDto);
           return RemoveBgResponse.builder()
                   .success(true)
                   .data(user)
                   .status (HttpStatus.OK)
                   .build();
       }catch(Exception e){
           return RemoveBgResponse.builder()
                   .success(false)
                   .data(e.getMessage())
                   .status (HttpStatus.INTERNAL_SERVER_ERROR)
                   .build();
       }
    }

    @GetMapping("/credits")
    public ResponseEntity<?> getUserCredits(Authentication authentication) {
        try {
            String clerkId = authentication.getName();
            UserDto existingUser = service.getClerkUserId(clerkId);

            Map<String, Integer> map = new HashMap<>();
            map.put("credits", existingUser.getCredits());

            RemoveBgResponse response = RemoveBgResponse.builder()
                    .status(HttpStatus.OK)
                    .success(true)
                    .data(map)
                    .build();

            return ResponseEntity.status(HttpStatus.OK).body(response);

        } catch (Exception e) {

            RemoveBgResponse response = RemoveBgResponse.builder()
                    .status(HttpStatus.FORBIDDEN)
                    .success(false)
                    .data("User does not have permission")
                    .build();

            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }
    }

}
