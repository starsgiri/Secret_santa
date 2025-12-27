package com.secretsanta.repository;

import com.secretsanta.entity.GiftExchange;
import com.secretsanta.entity.Group;
import com.secretsanta.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GiftExchangeRepository extends JpaRepository<GiftExchange, Long> {
    List<GiftExchange> findByGroup(Group group);
    List<GiftExchange> findByProposer(User proposer);
    List<GiftExchange> findByReceiver(User receiver);
    List<GiftExchange> findByStatus(GiftExchange.ExchangeStatus status);
    List<GiftExchange> findByReceiverAndStatus(User receiver, GiftExchange.ExchangeStatus status);
}
