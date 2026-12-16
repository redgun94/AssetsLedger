package com.avocadotech.assetsledger.auth;

import com.avocadotech.assetsledger.security.AuthenticatedUser;
import com.avocadotech.assetsledger.security.TokenService;
import com.avocadotech.assetsledger.user.AccountStatus;
import com.avocadotech.assetsledger.user.User;
import com.avocadotech.assetsledger.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Runs against the local database; @Transactional rolls every change back. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LogoutIntegrationTest {

    @Autowired MockMvc mockMvc;
    @Autowired TokenService tokenService;
    @Autowired UserRepository userRepository;
    @Autowired JwtEncoder jwtEncoder;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setEmail("logout-" + UUID.randomUUID() + "@example.com");
        user.setPassword("not-a-real-hash");
        user.setName("Daniela");
        user.setLastName("Ortiz");
        user.setPhone("3055550100");
        user.setRole(User.Role.USER);
        user.setAccountStatus(AccountStatus.ACTIVE);
        user = userRepository.saveAndFlush(user);
    }

    @Test
    @DisplayName("logout: the token stops working")
    void logoutRevokesToken() throws Exception {
        String token = bearer();
        mockMvc.perform(get("/api/v1/me").header("Authorization", token)).andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/auth/logout").header("Authorization", token)).andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/me").header("Authorization", token)).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("logout: closes the user's sessions on every device")
    void logoutClosesAllSessions() throws Exception {
        String token = bearer();
        String otherDevice = bearer();

        mockMvc.perform(post("/api/v1/auth/logout").header("Authorization", token)).andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/me").header("Authorization", otherDevice)).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("logout: signing in again right away works")
    void loginAfterLogout() throws Exception {
        mockMvc.perform(post("/api/v1/auth/logout").header("Authorization", bearer())).andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/me").header("Authorization", bearer())).andExpect(status().isOk());
    }

    @Test
    @DisplayName("logout: other users are not affected")
    void logoutKeepsOtherUsers() throws Exception {
        String token = bearer();
        setUp(); // switches to a second user

        mockMvc.perform(post("/api/v1/auth/logout").header("Authorization", token)).andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/me").header("Authorization", bearer())).andExpect(status().isOk());
    }

    @Test
    @DisplayName("logout: also closes tokens issued before iat_ms existed")
    void logoutRevokesTokensWithoutMillis() throws Exception {
        Instant issuedAt = Instant.now().minusSeconds(60);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getId().toString())
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plusSeconds(3600))
                .claim("role", "USER")
                .build();
        String token = "Bearer " + jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        mockMvc.perform(get("/api/v1/me").header("Authorization", token)).andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/auth/logout").header("Authorization", token)).andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/me").header("Authorization", token)).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("logout: without a token answers 401")
    void logoutRequiresToken() throws Exception {
        mockMvc.perform(post("/api/v1/auth/logout")).andExpect(status().isUnauthorized());
    }

    private String bearer() {
        return "Bearer " + tokenService.issue(new AuthenticatedUser(user)).accessToken();
    }
}
