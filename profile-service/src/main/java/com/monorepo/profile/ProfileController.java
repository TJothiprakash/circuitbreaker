package com.monorepo.profile;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class ProfileController {

    @GetMapping("/profile/{id}")
    public Map<String, String> getProfile(@PathVariable String id) {
        Map<String, String> profile = new HashMap<>();
        profile.put("id", id);
        profile.put("name", "User " + id);
        return profile;
    }

    @GetMapping("/health")
    public String health() {
        return "OK";
    }
}
