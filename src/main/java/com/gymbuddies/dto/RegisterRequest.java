package com.gymbuddies.dto;

import lombok.Data;

@Data
public class RegisterRequest {
    private String name;
    private String email;
    private String password;
    private boolean buyMembership = false;
    private int membershipMonths = 1; // 1,3,6,12
}
