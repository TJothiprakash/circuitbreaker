package com.monorepo.post;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class PostController {

    private final ProfileClient profileClient;

    public PostController(ProfileClient profileClient) {
        this.profileClient = profileClient;
    }

    @GetMapping("/post/{id}")
    public Map<String, Object> getPost(@PathVariable String id) {
        Map<String, String> profile = profileClient.getProfile(id);
        return Map.of(
                "postId", id,
                "content", "This is post content for post " + id,
                "user", profile
        );
    }

    @GetMapping("/health")
    public String health() {
        return "OK";
    }
}
