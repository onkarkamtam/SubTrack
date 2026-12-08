package com.subtrack.model;

import jakarta.persistence.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Entity
@Table(name = "subscriptions")
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 100)
    private String provider;

    @Column(nullable = false, length = 50)
    private String category;

    @Column(nullable = false)
    private double amount;

    @Column(name = "billing_cycle", nullable = false, length = 30)
    private String billingCycle;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "next_billing_date")
    private LocalDate nextBillingDate;

    @Column(nullable = false, length = 30)
    private String status = "Active";

    @Column(length = 500)
    private String notes;

    /** Owner. Nullable only so rows created before login existed can still be migrated. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    public Subscription() {}

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getBillingCycle() { return billingCycle; }
    public void setBillingCycle(String billingCycle) { this.billingCycle = billingCycle; }

    public LocalDate getNextBillingDate() { return nextBillingDate; }
    public void setNextBillingDate(LocalDate nextBillingDate) { this.nextBillingDate = nextBillingDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    @Transient
    public double getMonthlyEquivalent() {
        if (amount <= 0) return 0;
        if ("Yearly".equalsIgnoreCase(billingCycle)) return amount / 12.0;
        if ("Weekly".equalsIgnoreCase(billingCycle)) return amount * 4.33;
        return amount;
    }

    @Transient
    public double getYearlyEquivalent() {
        return getMonthlyEquivalent() * 12.0;
    }
}
