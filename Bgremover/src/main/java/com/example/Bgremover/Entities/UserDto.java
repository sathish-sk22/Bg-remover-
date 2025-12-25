package com.example.Bgremover.Entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserDto {
    private String clerkId;
    private String email;
    private String firstname;
    private String lastname;
    private String photoUrl;
    private Integer credits;

}
