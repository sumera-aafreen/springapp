package com.example.sumera.sumera.repository;

import com.example.sumera.sumera.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByUsername(String username);
    
    Optional<User> findByEmail(String email);
    
    boolean existsByUsername(String username);
    
    boolean existsByEmail(String email);
    
    List<User> findByRole(User.UserRole role);
    
    List<User> findByIsActiveTrue();
    
    List<User> findByVerificationStatusTrue();
    
    @Query("SELECT u FROM User u WHERE u.expertise LIKE %:expertise%")
    List<User> findByExpertiseContaining(@Param("expertise") String expertise);
    
    @Query("SELECT u FROM User u WHERE u.role = :role AND u.isActive = true")
    List<User> findActiveUsersByRole(@Param("role") User.UserRole role);
    
    // Pagination and sorting methods
    Page<User> findAll(Pageable pageable);
    
    Page<User> findByRole(User.UserRole role, Pageable pageable);
    
    Page<User> findByIsActiveTrue(Pageable pageable);
    
    @Query("SELECT u FROM User u WHERE u.expertise LIKE %:expertise%")
    Page<User> findByExpertiseContaining(@Param("expertise") String expertise, Pageable pageable);
    
    @Query("SELECT u FROM User u WHERE u.role = :role AND u.isActive = true")
    Page<User> findActiveUsersByRole(@Param("role") User.UserRole role, Pageable pageable);
}
