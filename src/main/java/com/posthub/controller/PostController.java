package com.posthub.controller;

import com.posthub.dto.PostRequest;
import com.posthub.dto.PostResponse;
import com.posthub.service.PostService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/posts")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:5173"})
public class PostController {
    
    @Autowired
    private PostService postService;
    
    // Public endpoints
    @GetMapping("/public/all")
    public ResponseEntity<List<PostResponse>> getAllPosts() {
        List<PostResponse> posts = postService.getAllPosts();
        return ResponseEntity.ok(posts);
    }
    
    @GetMapping("/public/search")
    public ResponseEntity<List<PostResponse>> searchPosts(@RequestParam String searchTerm) {
        List<PostResponse> posts = postService.searchPosts(searchTerm);
        return ResponseEntity.ok(posts);
    }
    
    @GetMapping("/public/stats")
    public ResponseEntity<Map<String, Long>> getStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("totalPosts", postService.getTotalPostsCount());
        stats.put("activeUsers", postService.getActiveUsersCount());
        stats.put("postsWithImages", postService.getPostsWithImagesCount());
        return ResponseEntity.ok(stats);
    }
    
    // Protected endpoints
    @GetMapping("/my-posts")
    public ResponseEntity<List<PostResponse>> getCurrentUserPosts() {
        List<PostResponse> posts = postService.getCurrentUserPosts();
        return ResponseEntity.ok(posts);
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PostResponse>> getUserPosts(@PathVariable Long userId) {
        List<PostResponse> posts = postService.getUserPosts(userId);
        return ResponseEntity.ok(posts);
    }
    
    @GetMapping("/{postId}")
    public ResponseEntity<PostResponse> getPostById(@PathVariable Long postId) {
        try {
            PostResponse post = postService.getPostById(postId);
            return ResponseEntity.ok(post);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createPost(@Valid @RequestBody PostRequest postRequest) {
        try {
            PostResponse post = postService.createPost(postRequest);
            return ResponseEntity.ok(post);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Failed to create post");
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{postId}")
    public ResponseEntity<?> updatePost(@PathVariable Long postId, @Valid @RequestBody PostRequest postRequest) {
        try {
            PostResponse post = postService.updatePost(postId, postRequest);
            return ResponseEntity.ok(post);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @DeleteMapping("/{postId}")
    public ResponseEntity<?> deletePost(@PathVariable Long postId) {
        try {
            postService.deletePost(postId);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Post deleted successfully");
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
