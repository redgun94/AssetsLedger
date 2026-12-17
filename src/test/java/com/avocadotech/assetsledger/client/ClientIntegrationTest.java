package com.avocadotech.assetsledger.client;

import com.avocadotech.assetsledger.company.Company;
import com.avocadotech.assetsledger.company.CompanyType;
import com.avocadotech.assetsledger.loanofficer.LoanOfficer;
import com.avocadotech.assetsledger.loanofficer.OfficerType;
import com.avocadotech.assetsledger.security.AuthenticatedUser;
import com.avocadotech.assetsledger.security.TokenService;
import com.avocadotech.assetsledger.user.AccountStatus;
import com.avocadotech.assetsledger.user.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Runs against the local database; @Transactional rolls every change back. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ClientIntegrationTest {

    private static final String URL = "/api/v1/me/clients";
    private static final String BODY = """
            {"email": "ana@example.com", "firstName": "Ana", "lastName": "Ortiz", "phone": "3055551234", "ssnLast4": "1234",
             "address": {"street": "200 S Biscayne Blvd", "city": "Miami", "state": "FL", "zipCode": "33131"},
             "loanNumber": " LN-20458 ", "lender": ""}
            """;

    @Autowired MockMvc mockMvc;
    @Autowired TokenService tokenService;
    @Autowired ClientRepository clientRepository;
    @Autowired EntityManager entityManager;

    private LoanOfficer owner;
    private Client client;

    @BeforeEach
    void setUp() {
        owner = persistLoanOfficer();
        client = new Client();
        client.setLoanOfficer(owner);
        client.setEmail("ana@example.com");
        client.setFirstName("Ana");
        client.setLastName("Ortiz");
        client.setPhone("3055551234");
        client.setServiceStatus(Client.ServiceStatus.NO_ACTION);
        client = clientRepository.saveAndFlush(client);
    }

    @Test
    @DisplayName("deactivate: leaves the default list and becomes read-only, keeping the data")
    void deactivateHidesClientAndKeepsData() throws Exception {
        String url = URL + "/" + client.getId();

        call(delete(url), owner).andExpect(status().isNoContent());
        entityManager.flush();
        entityManager.clear();

        call(get(URL), owner).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        call(get(URL).param("includeDeactivated", "true"), owner).andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].deletedAt").isNotEmpty());
        call(get(url), owner).andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("ana@example.com"))
                .andExpect(jsonPath("$.deletedAt").isNotEmpty());
        call(put(url).content(BODY), owner).andExpect(status().isNotFound());
        call(delete(url), owner).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("deactivate: the email can be used for a new client")
    void deactivateFreesEmail() throws Exception {
        call(post(URL).content(BODY), owner).andExpect(status().isConflict());

        call(delete(URL + "/" + client.getId()), owner).andExpect(status().isNoContent());

        call(post(URL).content(BODY), owner).andExpect(status().isOk());
        entityManager.flush(); // the database index must accept it too
    }

    @Test
    @DisplayName("update: stores the SSN digits, address and optional loan data")
    void updateStoresDetails() throws Exception {
        String url = URL + "/" + client.getId();
        // Clients created before these fields existed have none of them.
        call(get(url), owner).andExpect(status().isOk())
                .andExpect(jsonPath("$.ssnLast4").isEmpty()).andExpect(jsonPath("$.address").isEmpty());

        call(put(url).content(BODY), owner).andExpect(status().isOk());
        entityManager.flush();
        entityManager.clear();

        call(get(url), owner).andExpect(status().isOk())
                .andExpect(jsonPath("$.ssnLast4").value("1234"))
                .andExpect(jsonPath("$.address.street").value("200 S Biscayne Blvd"))
                .andExpect(jsonPath("$.address.zipCode").value("33131"))
                .andExpect(jsonPath("$.loanNumber").value("LN-20458"))
                .andExpect(jsonPath("$.lender").isEmpty())
                .andExpect(jsonPath("$.deletedAt").isEmpty());
    }

    @Test
    @DisplayName("update: rejects a full SSN and an incomplete address")
    void updateValidatesDetails() throws Exception {
        String body = BODY.replace("\"1234\"", "\"123456789\"").replace("\"Miami\"", "\"\"");

        call(put(URL + "/" + client.getId()).content(body), owner).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.ssnLast4").exists())
                .andExpect(jsonPath("$.errors['address.city']").exists());
    }

    @Test
    @DisplayName("deactivate: 404 for another loan officer's client")
    void cannotDeactivateClientOfAnotherLoanOfficer() throws Exception {
        call(delete(URL + "/" + client.getId()), persistLoanOfficer()).andExpect(status().isNotFound());

        assertThat(client.getDeletedAt()).isNull();
    }

    private ResultActions call(MockHttpServletRequestBuilder request, LoanOfficer as) throws Exception {
        String token = tokenService.issue(new AuthenticatedUser(as.getUser())).accessToken();
        return mockMvc.perform(request
                .contentType(MediaType.APPLICATION_JSON)
                .header("Authorization", "Bearer " + token));
    }

    private LoanOfficer persistLoanOfficer() {
        User user = new User();
        user.setEmail("lo-" + UUID.randomUUID() + "@example.com");
        user.setPassword("not-a-real-hash");
        user.setName("Daniela");
        user.setLastName("Ortiz");
        user.setPhone("3055550100");
        user.setRole(User.Role.USER);
        user.setAccountStatus(AccountStatus.ACTIVE);
        entityManager.persist(user);

        Company company = new Company();
        company.setName("Sunshine Home Lending LLC");
        company.setCompanyType(CompanyType.LENDER);
        entityManager.persist(company);

        LoanOfficer loanOfficer = new LoanOfficer();
        loanOfficer.setUser(user);
        loanOfficer.setCompany(company);
        loanOfficer.setOfficerType(OfficerType.PROCESSOR);
        entityManager.persist(loanOfficer);
        entityManager.flush();
        return loanOfficer;
    }
}
