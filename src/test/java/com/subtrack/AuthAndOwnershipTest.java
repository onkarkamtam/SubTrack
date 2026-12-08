package com.subtrack;

import com.subtrack.model.Subscription;
import com.subtrack.model.User;
import com.subtrack.repository.PaymentRecordRepository;
import com.subtrack.repository.SubscriptionRepository;
import com.subtrack.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthAndOwnershipTest {

    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired SubscriptionRepository subs;
    @Autowired PaymentRecordRepository payments;
    @Autowired PasswordEncoder encoder;

    private void register(String name, String email, String pw) throws Exception {
        mvc.perform(post("/register").with(csrf())
                .param("fullName", name).param("email", email)
                .param("password", pw).param("confirmPassword", pw))
           .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login"));
    }

    private MockHttpSession login(String email, String pw) throws Exception {
        MvcResult r = mvc.perform(post("/login").with(csrf()).param("email", email).param("password", pw))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/")).andReturn();
        return (MockHttpSession) r.getRequest().getSession(false);
    }

    @Test
    void protectedRoutesRedirectToLogin() throws Exception {
        for (String url : new String[]{"/", "/subscriptions/new", "/subscriptions/edit/1", "/subscriptions/1/payments"}) {
            mvc.perform(get(url)).andExpect(status().is3xxRedirection())
               .andExpect(redirectedUrlPattern("**/login"));
        }
        mvc.perform(post("/subscriptions/delete/1").with(csrf()))
           .andExpect(status().is3xxRedirection()).andExpect(redirectedUrlPattern("**/login"));
        mvc.perform(get("/login")).andExpect(status().isOk()).andExpect(forwardedUrl("/WEB-INF/jsp/login.jsp"));
        mvc.perform(get("/register")).andExpect(status().isOk());
        mvc.perform(get("/css/style.css")).andExpect(status().isOk());
    }

    @Test
    void registrationHashesPasswordAndValidates() throws Exception {
        register("Alice A", "Alice@Example.com", "secret123");
        User u = users.findByEmailIgnoreCase("alice@example.com").orElseThrow();
        assertThat(u.getEmail()).isEqualTo("alice@example.com");
        assertThat(u.getPasswordHash()).isNotEqualTo("secret123").startsWith("$2");
        assertThat(encoder.matches("secret123", u.getPasswordHash())).isTrue();

        // duplicate (case-insensitive)
        mvc.perform(post("/register").with(csrf()).param("fullName", "X").param("email", "ALICE@example.com")
                .param("password", "secret123").param("confirmPassword", "secret123"))
           .andExpect(status().isOk()).andExpect(model().attributeExists("error"));
        // weak, mismatch, bad email
        for (String[] c : new String[][]{{"a@b.com", "short1", "short1"}, {"a@b.com", "allletters", "allletters"},
                {"a@b.com", "secret123", "different1"}, {"not-an-email", "secret123", "secret123"}}) {
            mvc.perform(post("/register").with(csrf()).param("fullName", "X").param("email", c[0])
                    .param("password", c[1]).param("confirmPassword", c[2]))
               .andExpect(status().isOk()).andExpect(model().attributeExists("error"));
        }
        assertThat(users.existsByEmailIgnoreCase("a@b.com")).isFalse();
    }

    @Test
    void loginLogoutAndCsrf() throws Exception {
        register("Bob", "bob@example.com", "secret123");
        mvc.perform(post("/login").with(csrf()).param("email", "bob@example.com").param("password", "wrong999"))
           .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/login?error"));
        mvc.perform(post("/login").param("email", "bob@example.com").param("password", "secret123"))
           .andExpect(status().isForbidden());                       // no CSRF token
        MockHttpSession s = login("bob@example.com", "secret123");
        mvc.perform(get("/").session(s)).andExpect(status().isOk()).andExpect(forwardedUrl("/WEB-INF/jsp/dashboard.jsp"));
        mvc.perform(get("/login").session(s)).andExpect(redirectedUrl("/"));
        mvc.perform(post("/logout").session(s)).andExpect(status().isForbidden());
        mvc.perform(post("/logout").session(s).with(csrf())).andExpect(redirectedUrl("/login?logout"));
        mvc.perform(get("/").session(s)).andExpect(status().is3xxRedirection());
    }

    @Test
    void crudAndIsolationBetweenUsers() throws Exception {
        register("Carol", "carol@example.com", "secret123");
        register("Dave", "dave@example.com", "secret123");
        MockHttpSession carol = login("carol@example.com", "secret123");
        MockHttpSession dave = login("dave@example.com", "secret123");

        // CREATE (attempt to smuggle another owner / id via form params is ignored)
        mvc.perform(post("/subscriptions/save").session(carol).with(csrf())
                .param("name", "Netflix").param("category", "Entertainment").param("amount", "9.99")
                .param("billingCycle", "Monthly").param("user.id", "999").param("id", "12345"))
           .andExpect(redirectedUrl("/"));
        Subscription s = subs.findAll().stream().filter(x -> x.getName().equals("Netflix")).findFirst().orElseThrow();
        Long id = s.getId();
        assertThat(subs.findByIdAndUser_Id(id, users.findByEmailIgnoreCase("carol@example.com").orElseThrow().getId())).isPresent();

        // READ: dashboard lists only own
        mvc.perform(get("/").session(carol)).andExpect(model().attribute("totalCount", 1));
        mvc.perform(get("/").session(dave)).andExpect(model().attribute("totalCount", 0));

        // Dave cannot view / edit / update / pay / delete Carol's subscription
        mvc.perform(get("/subscriptions/edit/" + id).session(dave)).andExpect(redirectedUrl("/")).andExpect(flash().attributeExists("error"));
        mvc.perform(get("/subscriptions/" + id + "/payments").session(dave)).andExpect(redirectedUrl("/")).andExpect(flash().attributeExists("error"));
        mvc.perform(post("/subscriptions/update").session(dave).with(csrf()).param("id", "" + id).param("name", "HACKED")
                .param("category", "Other").param("amount", "1")).andExpect(flash().attributeExists("error"));
        mvc.perform(post("/subscriptions/" + id + "/payments").session(dave).with(csrf()).param("amount", "5"))
           .andExpect(flash().attributeExists("error"));
        mvc.perform(post("/subscriptions/delete/" + id).session(dave).with(csrf())).andExpect(flash().attributeExists("error"));
        assertThat(subs.findById(id).orElseThrow().getName()).isEqualTo("Netflix");
        assertThat(payments.findBySubscription_IdOrderByPaymentDateDesc(id)).isEmpty();

        // Carol: UPDATE, payments, history, DELETE
        mvc.perform(post("/subscriptions/update").session(carol).with(csrf()).param("id", "" + id).param("name", "Netflix Premium")
                .param("category", "Entertainment").param("amount", "15.49").param("billingCycle", "Yearly").param("status", "Active"))
           .andExpect(redirectedUrl("/")).andExpect(flash().attributeExists("message"));
        Subscription updated = subs.findById(id).orElseThrow();
        assertThat(updated.getName()).isEqualTo("Netflix Premium");
        assertThat(updated.getBillingCycle()).isEqualTo("Yearly");

        mvc.perform(post("/subscriptions/" + id + "/payments").session(carol).with(csrf())
                .param("paymentDate", "2026-01-15").param("amount", "15.49").param("paymentMethod", "Card"))
           .andExpect(redirectedUrl("/subscriptions/" + id + "/payments")).andExpect(flash().attributeExists("message"));
        mvc.perform(get("/subscriptions/" + id + "/payments").session(carol))
           .andExpect(status().isOk()).andExpect(model().attribute("payments", org.hamcrest.Matchers.hasSize(1)));
        mvc.perform(get("/subscriptions/edit/" + id).session(carol)).andExpect(status().isOk());

        mvc.perform(post("/subscriptions/delete/" + id).session(carol).with(csrf())).andExpect(flash().attributeExists("message"));
        assertThat(subs.findById(id)).isEmpty();
        assertThat(payments.findAll()).isEmpty();
    }
}
