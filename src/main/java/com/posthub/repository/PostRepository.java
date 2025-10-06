package com.posthub.repository;

import com.posthub.entity.Post;
import com.posthub.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findByUserOrderByCreatedAtDesc(User user);
    List<Post> findAllByOrderByCreatedAtDesc();
    
    @Query("SELECT p FROM Post p WHERE p.title LIKE %:searchTerm% OR p.description LIKE %:searchTerm% OR p.caption LIKE %:searchTerm% ORDER BY p.createdAt DESC")
    List<Post> findBySearchTerm(@Param("searchTerm") String searchTerm);
    
    @Query("SELECT COUNT(p) FROM Post p WHERE p.user = :user")
    long countByUser(@Param("user") User user);
    
    @Query("SELECT COUNT(DISTINCT p.user) FROM Post p")
    long countDistinctUsers();
    
    @Query("SELECT COUNT(p) FROM Post p WHERE p.image IS NOT NULL AND p.image != ''")
    long countPostsWithImages();
}
