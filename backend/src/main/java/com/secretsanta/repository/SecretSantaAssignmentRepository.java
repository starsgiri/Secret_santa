package com.secretsanta.repository;

import com.secretsanta.entity.Group;
import com.secretsanta.entity.SecretSantaAssignment;
import com.secretsanta.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SecretSantaAssignmentRepository extends JpaRepository<SecretSantaAssignment, Long> {
    List<SecretSantaAssignment> findByGroup(Group group);
    Optional<SecretSantaAssignment> findByGroupAndGiver(Group group, User giver);
    List<SecretSantaAssignment> findByGiver(User giver);
    List<SecretSantaAssignment> findByReceiver(User receiver);
    Boolean existsByGroupAndGiver(Group group, User giver);
}
