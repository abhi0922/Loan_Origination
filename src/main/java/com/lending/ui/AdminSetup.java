package com.lending.ui;

import com.lending.model.User;
import com.lending.model.UserRole;
import com.lending.service.AuthenticationService;

public class AdminSetup {

    public static void main(String[] args) throws Exception {

        User admin = new User();

        admin.setFullName("System Administrator");
        admin.setEmail("admin@gmail.com");
        admin.setMobile("9999999999");
        admin.setPassword("Admin@123");
        admin.setRole(UserRole.ADMIN.name());

        AuthenticationService auth = new AuthenticationService();

        System.out.println(
                auth.createAdmin(admin)
                        ? "Admin created successfully!"
                        : "Admin creation failed!"
        );
    }
}