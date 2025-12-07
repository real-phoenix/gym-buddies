package com.gymbuddies.config;

import com.gymbuddies.service.UserService;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class AdminSeeder {
    private final UserService userService;
    public AdminSeeder(UserService userService) { this.userService = userService; }

    @PostConstruct
    public void init() {
        try {
            userService.createAdmin("gym", "gym@gmail.com", "gym1234");
            System.out.println("Admin seeded");
        } catch (Exception ex) {
            System.out.println("Admin seeder: admin exists or error");
        }
    }
}
