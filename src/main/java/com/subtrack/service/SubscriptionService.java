package com.subtrack.service;

import com.subtrack.model.PaymentRecord;
import com.subtrack.model.Subscription;
import com.subtrack.repository.PaymentRecordRepository;
import com.subtrack.repository.SubscriptionRepository;
import com.subtrack.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final PaymentRecordRepository paymentRepository;
    private final UserRepository userRepository;

    public SubscriptionService(SubscriptionRepository subscriptionRepository,
                               PaymentRecordRepository paymentRepository,
                               UserRepository userRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<Subscription> findAllSubscriptions(Long userId) {
        return subscriptionRepository.findByUser_Id(userId);
    }

    /** Returns the subscription only if it belongs to the given user. */
    @Transactional(readOnly = true)
    public Subscription findSubscription(Long userId, Long id) {
        return subscriptionRepository.findByIdAndUser_Id(id, userId)
                .orElseThrow(() -> new IllegalArgumentException("Subscription not found: " + id));
    }

    public Subscription createSubscription(Long userId, Subscription input) {
        validate(input);
        input.setId(null);
        input.setUser(userRepository.getReferenceById(userId));
        return subscriptionRepository.save(input);
    }

    public Subscription updateSubscription(Long userId, Subscription input) {
        Subscription existing = findSubscription(userId, input.getId()); // ownership check
        validate(input);
        existing.setName(input.getName());
        existing.setProvider(input.getProvider());
        existing.setCategory(input.getCategory());
        existing.setAmount(input.getAmount());
        existing.setBillingCycle(input.getBillingCycle());
        existing.setNextBillingDate(input.getNextBillingDate());
        existing.setStatus(input.getStatus());
        existing.setNotes(input.getNotes());
        return subscriptionRepository.save(existing);
    }

    private void validate(Subscription subscription) {
        if (subscription.getName() == null || subscription.getName().isBlank()) {
            throw new IllegalArgumentException("Subscription name is required.");
        }
        if (subscription.getCategory() == null || subscription.getCategory().isBlank()) {
            throw new IllegalArgumentException("Please choose a category.");
        }
        if (subscription.getAmount() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (subscription.getBillingCycle() == null || subscription.getBillingCycle().isBlank()) {
            subscription.setBillingCycle("Monthly");
        }
        subscription.setName(subscription.getName().trim());
        if (subscription.getStatus() == null || subscription.getStatus().isBlank()) {
            subscription.setStatus("Active");
        }
    }

    public void deleteSubscription(Long userId, Long id) {
        Subscription subscription = findSubscription(userId, id);
        List<PaymentRecord> payments = paymentRepository
                .findBySubscription_IdOrderByPaymentDateDesc(id);
        paymentRepository.deleteAll(payments);
        subscriptionRepository.delete(subscription);
    }

    public PaymentRecord recordPayment(Long userId, Long subscriptionId, PaymentRecord payment) {
        Subscription subscription = findSubscription(userId, subscriptionId);
        payment.setId(null);
        payment.setSubscription(subscription);
        if (payment.getPaymentDate() == null) payment.setPaymentDate(LocalDate.now());
        if (payment.getAmount() <= 0) payment.setAmount(subscription.getAmount());
        return paymentRepository.save(payment);
    }

    @Transactional(readOnly = true)
    public List<PaymentRecord> getPaymentHistory(Long userId, Long subscriptionId) {
        findSubscription(userId, subscriptionId);
        return paymentRepository.findBySubscription_IdOrderByPaymentDateDesc(subscriptionId);
    }
}
