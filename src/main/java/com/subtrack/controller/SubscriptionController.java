package com.subtrack.controller;

import com.subtrack.model.PaymentRecord;
import com.subtrack.model.Subscription;
import com.subtrack.security.AppUserDetails;
import com.subtrack.service.SubscriptionService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Controller
public class SubscriptionController {

    private final SubscriptionService service;

    public SubscriptionController(SubscriptionService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String dashboard(@RequestParam(name = "keyword", required = false, defaultValue = "") String keyword,
                            @RequestParam(name = "category", required = false, defaultValue = "All") String category,
                            @RequestParam(name = "status", required = false, defaultValue = "All") String status,
                            @AuthenticationPrincipal AppUserDetails me,
                            Model model) {

        List<Subscription> all = service.findAllSubscriptions(me.getId());

        List<Subscription> filtered = all.stream()
                .filter(s -> keyword.isBlank()
                        || contains(s.getName(), keyword)
                        || contains(s.getProvider(), keyword))
                .filter(s -> "All".equals(category) || category.equalsIgnoreCase(s.getCategory()))
                .filter(s -> "All".equals(status) || status.equalsIgnoreCase(s.getStatus()))
                .sorted(Comparator.comparing(Subscription::getName, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());

        LocalDate today = LocalDate.now();
        LocalDate nextWeek = today.plusDays(7);

        List<Subscription> upcoming = all.stream()
                .filter(s -> "Active".equalsIgnoreCase(s.getStatus()))
                .filter(s -> s.getNextBillingDate() != null)
                .filter(s -> !s.getNextBillingDate().isBefore(today)
                        && !s.getNextBillingDate().isAfter(nextWeek))
                .sorted(Comparator.comparing(Subscription::getNextBillingDate))
                .collect(Collectors.toList());

        double monthlyTotal = all.stream()
                .filter(s -> "Active".equalsIgnoreCase(s.getStatus()))
                .mapToDouble(Subscription::getMonthlyEquivalent).sum();

        Map<String, Double> categorySpend = new LinkedHashMap<>();
        for (Subscription s : all) {
            if ("Active".equalsIgnoreCase(s.getStatus())) {
                categorySpend.merge(s.getCategory(), s.getMonthlyEquivalent(), Double::sum);
            }
        }

        model.addAttribute("subscriptions", filtered);
        model.addAttribute("totalCount", all.size());
        model.addAttribute("activeCount", all.stream().filter(s -> "Active".equalsIgnoreCase(s.getStatus())).count());
        model.addAttribute("cancelledCount", all.stream().filter(s -> "Cancelled".equalsIgnoreCase(s.getStatus())).count());
        model.addAttribute("monthlyTotal", monthlyTotal);
        model.addAttribute("yearlyTotal", monthlyTotal * 12);
        model.addAttribute("upcoming", upcoming);
        model.addAttribute("categorySpend", categorySpend);
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("selectedStatus", status);
        return "dashboard";
    }

    @GetMapping("/subscriptions/new")
    public String newSubscription(Model model) {
        model.addAttribute("subscription", new Subscription());
        model.addAttribute("pageTitle", "Add subscription");
        model.addAttribute("formAction", "/subscriptions/save");
        return "subscription-form";
    }

    @PostMapping("/subscriptions/save")
    public String save(@ModelAttribute Subscription subscription,
                       @AuthenticationPrincipal AppUserDetails me, RedirectAttributes redirect) {
        subscription.setId(null); // a new record must never overwrite an existing one
        subscription.setUser(null); // ownership comes from the session, never the form
        try {
            service.createSubscription(me.getId(), subscription);
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/subscriptions/new";
        }
        redirect.addFlashAttribute("message", "Subscription added successfully.");
        return "redirect:/";
    }

    @GetMapping("/subscriptions/edit/{id}")
    public String edit(@PathVariable("id") Long id, @AuthenticationPrincipal AppUserDetails me,
                       Model model, RedirectAttributes redirect) {
        Subscription existing;
        try {
            existing = service.findSubscription(me.getId(), id);
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/";
        }
        model.addAttribute("subscription", existing);
        model.addAttribute("pageTitle", "Edit subscription");
        model.addAttribute("formAction", "/subscriptions/update");
        return "subscription-form";
    }

    @PostMapping("/subscriptions/update")
    public String update(@ModelAttribute Subscription subscription,
                         @AuthenticationPrincipal AppUserDetails me, RedirectAttributes redirect) {
        if (subscription.getId() == null) {
            redirect.addFlashAttribute("error", "Missing subscription id.");
            return "redirect:/";
        }
        try {
            service.updateSubscription(me.getId(), subscription);
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/subscriptions/edit/" + subscription.getId();
        }
        redirect.addFlashAttribute("message", "Subscription updated successfully.");
        return "redirect:/";
    }

    @PostMapping("/subscriptions/delete/{id}")
    public String delete(@PathVariable("id") Long id, @AuthenticationPrincipal AppUserDetails me,
                         RedirectAttributes redirect) {
        try {
            service.deleteSubscription(me.getId(), id);
            redirect.addFlashAttribute("message", "Subscription and its payment history deleted.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/";
    }

    @GetMapping("/subscriptions/{id}/payments")
    public String paymentHistory(@PathVariable("id") Long id, @AuthenticationPrincipal AppUserDetails me,
                                 Model model, RedirectAttributes redirect) {
        Subscription existing;
        try {
            existing = service.findSubscription(me.getId(), id);
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/";
        }
        model.addAttribute("subscription", existing);
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("payments", service.getPaymentHistory(me.getId(), id));
        model.addAttribute("payment", new PaymentRecord());
        return "payment-history";
    }

    @PostMapping("/subscriptions/{id}/payments")
    public String addPayment(@PathVariable("id") Long id,
                             @ModelAttribute PaymentRecord payment,
                             @AuthenticationPrincipal AppUserDetails me,
                             RedirectAttributes redirect) {
        try {
            service.recordPayment(me.getId(), id, payment);
            redirect.addFlashAttribute("message", "Payment record added successfully.");
        } catch (IllegalArgumentException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/subscriptions/" + id + "/payments";
    }

    private boolean contains(String value, String keyword) {
        return value != null && value.toLowerCase(Locale.ROOT)
                .contains(keyword.toLowerCase(Locale.ROOT));
    }
}
