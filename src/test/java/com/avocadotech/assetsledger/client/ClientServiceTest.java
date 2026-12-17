package com.avocadotech.assetsledger.client;

import com.avocadotech.assetsledger.client.dto.ClientRequestDto;
import com.avocadotech.assetsledger.loanofficer.LoanOfficer;
import com.avocadotech.assetsledger.loanofficer.LoanOfficerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {
    @Mock
    ClientRepository clientRepository;
    @Mock
    LoanOfficerService loanOfficerService;
    @InjectMocks
    ClientService clientService;

    private final UUID userId = UUID.randomUUID();

    @Test
    @DisplayName("createClient: guarda el teléfono solo con 10 dígitos")
    void createClient_storesPhoneAsTenDigits() {
        when(loanOfficerService.findProfileOf(userId)).thenReturn(new LoanOfficer());
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        clientService.createClient(userId, new ClientRequestDto("ana@example.com", "Ana", "Ortiz", "+1 (305) 555-1234"));

        ArgumentCaptor<Client> captor = ArgumentCaptor.forClass(Client.class);
        verify(clientRepository).save(captor.capture());
        assertThat(captor.getValue().getPhone()).isEqualTo("3055551234");
    }

    @Test
    @DisplayName("updateClient: guarda el teléfono solo con 10 dígitos")
    void updateClient_storesPhoneAsTenDigits() {
        UUID clientId = UUID.randomUUID();
        Client client = new Client();
        client.setEmail("ana@example.com");
        when(loanOfficerService.findProfileOf(userId)).thenReturn(new LoanOfficer());
        when(clientRepository.findByIdAndLoanOfficerIdAndDeletedAtIsNull(any(), any())).thenReturn(Optional.of(client));
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        clientService.updateClient(clientId, userId, new ClientRequestDto("ana@example.com", "Ana", "Ortiz", "305.555.1234"));

        assertThat(client.getPhone()).isEqualTo("3055551234");
    }
}
