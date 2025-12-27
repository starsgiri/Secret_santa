package com.secretsanta.repository;

import com.secretsanta.entity.Group;
import com.secretsanta.entity.User;
import com.secretsanta.entity.WishlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WishlistItemRepository extends JpaRepository<WishlistItem, Long> {
    List<WishlistItem> findByUser(User user);
    List<WishlistItem> findByUserAndGroup(User user, Group group);
    List<WishlistItem> findByGroup(Group group);
}
