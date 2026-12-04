package com.expenseflow.api;

import com.expenseflow.api.repository.TransactionRepo;
import com.expenseflow.api.repository.UsersRepo;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * The whole flow through the real application on an in-memory database:
 * sign up, sign in, record money, and stay out of other people's data.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ExpenseFlowApiTest {

    @Autowired private MockMvc mvc;
    @Autowired private UsersRepo usersRepo;
    @Autowired private TransactionRepo transactionRepo;

    @BeforeEach
    void cleanDatabase() {
        transactionRepo.deleteAll();
        usersRepo.deleteAll();
    }

    private ResultActions postJson(String url, String json, String token) throws Exception {
        var request = post(url).contentType(MediaType.APPLICATION_JSON).content(json);
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return mvc.perform(request);
    }

    private void register(String email, String password) throws Exception {
        postJson("/api/auth/register",
                "{\"email\":\"" + email + "\",\"name\":\"Test User\",\"password\":\"" + password + "\"}", null)
                .andExpect(status().isCreated());
    }

    private String login(String email, String password) throws Exception {
        String body = postJson("/api/auth/login", "{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}", null)
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.data.token");
    }

    private String signUpAndIn(String email) throws Exception {
        register(email, "correct-horse-1");
        return login(email, "correct-horse-1");
    }

    private long addExpense(String token, String title, String amount) throws Exception {
        String body = postJson("/api/transactions",
                "{\"title\":\"" + title + "\",\"amount\":" + amount + ",\"type\":\"EXPENSE\",\"category\":\"Food\"}", token)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.data.id")).longValue();
    }

    @Test
    void passwordsAreStoredAsBcryptHashes() throws Exception {
        register("ann@example.com", "correct-horse-1");
        String stored = usersRepo.findByEmail("ann@example.com").orElseThrow().getPassword();
        assertThat(stored).startsWith("$2").doesNotContain("correct-horse-1");
    }

    @Test
    void loginReturnsATokenAndNeverThePassword() throws Exception {
        register("ann@example.com", "correct-horse-1");
        postJson("/api/auth/login", "{\"email\":\"ann@example.com\",\"password\":\"correct-horse-1\"}", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").isString())
                .andExpect(jsonPath("$.data.email").value("ann@example.com"))
                .andExpect(jsonPath("$.data.password").doesNotExist());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        register("ann@example.com", "correct-horse-1");
        postJson("/api/auth/login", "{\"email\":\"ann@example.com\",\"password\":\"guess\"}", null)
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registeringATakenEmailCannotOverwriteTheAccount() throws Exception {
        register("ann@example.com", "correct-horse-1");
        postJson("/api/auth/register",
                "{\"email\":\"ann@example.com\",\"name\":\"Mallory\",\"password\":\"mallory-pass-1\"}", null)
                .andExpect(status().isConflict());
        login("ann@example.com", "correct-horse-1");
    }

    @Test
    void oldUnprotectedEndpointsAreGone() throws Exception {
        postJson("/addUser", "{\"email\":\"ann@example.com\",\"name\":\"x\",\"password\":\"x\"}", null)
                .andExpect(result -> assertThat(result.getResponse().getStatus()).isGreaterThanOrEqualTo(400));
        postJson("/loginUser", "{\"userId\":\"ann@example.com\",\"password\":\"x\"}", null)
                .andExpect(result -> assertThat(result.getResponse().getStatus()).isGreaterThanOrEqualTo(400));
        assertThat(usersRepo.count()).isZero();
    }

    @Test
    void transactionsNeedAToken() throws Exception {
        mvc.perform(get("/api/transactions")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/transactions").header("Authorization", "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void ownerRecordsAndSummarisesTransactionsExactly() throws Exception {
        String token = signUpAndIn("ann@example.com");
        addExpense(token, "Coffee", "0.10");
        addExpense(token, "Snack", "0.20");

        mvc.perform(get("/api/transactions").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)))
                .andExpect(jsonPath("$.data[0].userEmail").doesNotExist());
        String summary = mvc.perform(get("/api/transactions/summary").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat(JsonPath.read(summary, "$.data.totalExpense").toString()).isEqualTo("0.3");
        assertThat(JsonPath.read(summary, "$.data.balance").toString()).isEqualTo("-0.3");
    }

    @Test
    void nobodyCanReadOrDeleteSomeoneElsesTransactions() throws Exception {
        String ann = signUpAndIn("ann@example.com");
        String bob = signUpAndIn("bob@example.com");
        long annsCoffee = addExpense(ann, "Coffee", "55.00");

        // The old API trusted ?userEmail=; it is ignored now, the token decides.
        mvc.perform(get("/api/transactions").param("userEmail", "ann@example.com").header("Authorization", "Bearer " + bob))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));
        mvc.perform(delete("/api/transactions/" + annsCoffee).header("Authorization", "Bearer " + bob))
                .andExpect(status().isNotFound());
        assertThat(transactionRepo.findById(annsCoffee)).isPresent();
    }

    @Test
    void invalidInputGetsFieldErrors() throws Exception {
        String token = signUpAndIn("ann@example.com");
        postJson("/api/transactions", "{\"title\":\"\",\"amount\":0,\"type\":\"EXPENSE\"}", token)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.errors.title").exists())
                .andExpect(jsonPath("$.errors.amount").exists());
        postJson("/api/auth/register", "{\"email\":\"not-an-email\",\"name\":\"\",\"password\":\"123\"}", null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void onlyTheWebAppOriginGetsCors() throws Exception {
        mvc.perform(options("/api/auth/login").header("Origin", "http://localhost:4200")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:4200"));
        mvc.perform(options("/api/auth/login").header("Origin", "https://evil.example")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }
}
