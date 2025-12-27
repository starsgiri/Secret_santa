package com.secretsanta.repository;

import com.secretsanta.entity.Group;
import com.secretsanta.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {
    Optional<Group> findByInviteCode(String inviteCode);
    List<Group> findByAdmin(User admin);
    List<Group> findByMembersContaining(User user);
    List<Group> findByIsActiveTrue();
}
