package com.subtrack.repository;

import com.subtrack.model.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    List<Subscription> findByUser_Id(Long userId);
    Optional<Subscription> findByIdAndUser_Id(Long id, Long userId);
}
