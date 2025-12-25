package com.example.Bgremover.Service;

import com.example.Bgremover.Entities.UserDto;
import com.example.Bgremover.Entities.UserEntity;
import com.example.Bgremover.Entities.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static com.fasterxml.jackson.databind.util.ClassUtil.name;

@Service
@RequiredArgsConstructor
public class UserSerivceImple implements UserService{

    private final UserRepository repo;
    @Override
    public UserDto saveUser(UserDto userDto){
        Optional<UserEntity> optinalUser=repo.findByClerkId(userDto.getClerkId());
        if(optinalUser.isPresent()){
            UserEntity existingUser=optinalUser.get();
            existingUser.setEmail(userDto.getEmail());
            existingUser.setFirstname(userDto.getFirstname());
            existingUser.setLastname(userDto.getLastname());
            existingUser.setPhotoUrl(userDto.getPhotoUrl());

            if(userDto.getCredits()!=null){
                existingUser.setCredits(userDto.getCredits());
            }
            existingUser=repo.save(existingUser);
            return maptoDto(existingUser);

        }
         UserEntity newUser=maptoEntity(userDto);
        repo.save(newUser);
        return maptoDto(newUser);
    }

    @Override
    public UserDto getClerkUserId(String clerkId) {
        UserEntity userEntity=repo.findByClerkId(clerkId).orElseThrow(()->new UsernameNotFoundException("user not found"));
        return maptoDto(userEntity);
    }

    @Override
    public void deleteUserByClerkId(String clerkId) {
        UserEntity user=repo.findByClerkId(clerkId).orElseThrow(()-> new UsernameNotFoundException("user not found"));
        repo.delete(user);
    }

    private UserEntity maptoEntity(UserDto userDto) {
        return UserEntity.builder()
                .clerkId(userDto.getClerkId())
                .firstname(userDto.getFirstname())
                .lastname(userDto.getLastname())
                .email(userDto.getEmail())
                .photoUrl(userDto.getPhotoUrl())
                .build();
    }

    private UserDto maptoDto(UserEntity newUser){
        return UserDto.builder()
                .clerkId(newUser.getClerkId())
                .credits(newUser.getCredits())
                .email(newUser.getEmail())
                .firstname(newUser.getFirstname())
                .lastname(newUser.getLastname())
                .photoUrl(newUser.getPhotoUrl())
                .build();
    }
}
