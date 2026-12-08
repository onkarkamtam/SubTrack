package com.subtrack.repository;

import com.subtrack.model.PaymentRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentRecordRepository extends JpaRepository<PaymentRecord, Long> {
    List<PaymentRecord> findBySubscription_IdOrderByPaymentDateDesc(Long subscriptionId);
}
