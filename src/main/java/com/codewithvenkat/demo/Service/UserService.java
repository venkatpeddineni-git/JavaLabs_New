package com.codewithvenkat.demo.Service;

import com.codewithvenkat.demo.Model.User;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    // Returns a mock user
    public User getUser() {
        return new User(1L, "Venkat", "ROLE_USER");

    }
}
