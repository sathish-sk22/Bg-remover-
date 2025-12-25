package com.example.Bgremover.Service;

import com.example.Bgremover.Entities.UserDto;

public interface UserService {

    UserDto saveUser(UserDto userDto);

    UserDto getClerkUserId(String clerkId);

    void deleteUserByClerkId(String clerkId);
}
