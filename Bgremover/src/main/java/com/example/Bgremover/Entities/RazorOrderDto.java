package com.example.Bgremover.Entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RazorOrderDto  {
    private String id;
    private String entity;
    private Integer amount;
    private String currency;
    private Date created_at;
    private String receipt;
}
