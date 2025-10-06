package com.posthub.service;

import com.posthub.dto.PostRequest;
import com.posthub.dto.PostResponse;
import com.posthub.entity.Post;
import com.posthub.entity.User;
import com.posthub.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PostService {
    
    @Autowired
    private PostRepository postRepository;
    
    @Autowired
    private AuthService authService;
    
    public List<PostResponse> getAllPosts() {
        List<Post> posts = postRepository.findAllByOrderByCreatedAtDesc();
        return posts.stream().map(PostResponse::new).collect(Collectors.toList());
    }
    
    public List<PostResponse> getUserPosts(Long userId) {
        User user = new User();
        user.setId(userId);
        List<Post> posts = postRepository.findByUserOrderByCreatedAtDesc(user);
        return posts.stream().map(PostResponse::new).collect(Collectors.toList());
    }
    
    public List<PostResponse> getCurrentUserPosts() {
        User currentUser = authService.getCurrentUser();
        List<Post> posts = postRepository.findByUserOrderByCreatedAtDesc(currentUser);
        return posts.stream().map(PostResponse::new).collect(Collectors.toList());
    }
    
    public List<PostResponse> searchPosts(String searchTerm) {
        List<Post> posts = postRepository.findBySearchTerm(searchTerm);
        return posts.stream().map(PostResponse::new).collect(Collectors.toList());
    }
    
    public PostResponse createPost(PostRequest postRequest) {
        User currentUser = authService.getCurrentUser();
        
        Post post = new Post();
        post.setTitle(postRequest.getTitle());
        post.setDescription(postRequest.getDescription());
        post.setCaption(postRequest.getCaption());
        post.setImage(postRequest.getImage());
        post.setUser(currentUser);
        
        Post savedPost = postRepository.save(post);
        return new PostResponse(savedPost);
    }
    
    public PostResponse updatePost(Long postId, PostRequest postRequest) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        
        User currentUser = authService.getCurrentUser();
        if (!post.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You can only update your own posts");
        }
        
        post.setTitle(postRequest.getTitle());
        post.setDescription(postRequest.getDescription());
        post.setCaption(postRequest.getCaption());
        post.setImage(postRequest.getImage());
        
        Post updatedPost = postRepository.save(post);
        return new PostResponse(updatedPost);
    }
    
    public void deletePost(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        
        User currentUser = authService.getCurrentUser();
        if (!post.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("You can only delete your own posts");
        }
        
        postRepository.delete(post);
    }
    
    public PostResponse getPostById(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));
        return new PostResponse(post);
    }
    
    public Long getTotalPostsCount() {
        return postRepository.count();
    }
    
    public Long getActiveUsersCount() {
        return postRepository.countDistinctUsers();
    }
    
    public Long getPostsWithImagesCount() {
        return postRepository.countPostsWithImages();
    }
}
