package com.example.HikingAdventuresProject.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.HikingAdventuresProject.Entity.CartItem;
import com.example.HikingAdventuresProject.Entity.Trail;
import com.example.HikingAdventuresProject.Entity.User;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUser(User user);
    Optional<CartItem> findByUserAndTrail(User user, Trail trail);
    void deleteByUser(User user);
    void deleteByUserAndTrail(User user, Trail trail);
}

