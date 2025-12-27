package com.secretsanta.repository;

import com.secretsanta.entity.Gift;
import com.secretsanta.entity.Group;
import com.secretsanta.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GiftRepository extends JpaRepository<Gift, Long> {
    List<Gift> findByUser(User user);
    List<Gift> findByUserAndGroup(User user, Group group);
    List<Gift> findByGroup(Group group);
    List<Gift> findByIsAvailableTrue();
    List<Gift> findByGroupAndIsAvailableTrue(Group group);
}
