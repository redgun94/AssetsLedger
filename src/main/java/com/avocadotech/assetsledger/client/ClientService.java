package com.avocadotech.assetsledger.client;

import com.avocadotech.assetsledger.client.dto.ClientRequestDto;
import com.avocadotech.assetsledger.client.dto.ClientResponseDto;
import com.avocadotech.assetsledger.client.exception.ClientEmailAlreadyExistsException;
import com.avocadotech.assetsledger.client.exception.ClientNotFoundException;
import com.avocadotech.assetsledger.common.address.AddressMapper;
import com.avocadotech.assetsledger.common.phone.PhoneNumbers;
import com.avocadotech.assetsledger.loanofficer.LoanOfficer;
import com.avocadotech.assetsledger.loanofficer.LoanOfficerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final LoanOfficerService loanOfficerService;

    public ClientService(ClientRepository clientRepository, LoanOfficerService loanOfficerService) {
        this.clientRepository = clientRepository;
        this.loanOfficerService = loanOfficerService;
    }

    @Transactional
    public ClientResponseDto createClient(UUID userId, ClientRequestDto clientRequestDto){

        LoanOfficer loanOfficerOwner = loanOfficerService.findProfileOf(userId);
        String email = clientRequestDto.email().trim().toLowerCase();

        if(clientRepository.existsByLoanOfficerIdAndEmailAndDeletedAtIsNull(loanOfficerOwner.getId(),email)){
            throw  new ClientEmailAlreadyExistsException(email);
        }

        Client client = new Client();
        applyDetails(client, clientRequestDto, email);
        client.setServiceStatus(Client.ServiceStatus.NO_ACTION);
        client.setLoanOfficer(loanOfficerOwner);
        Client saved =  clientRepository.save(client);

        return returnClientResponseDto(saved);
    }

    /** Also returns deactivated clients (deletedAt set), which can be viewed but not changed. */
    public ClientResponseDto getById(UUID clientId ,UUID userId) {
        LoanOfficer loanOfficer = loanOfficerService.findProfileOf(userId);
        return returnClientResponseDto(clientRepository.findByIdAndLoanOfficerId(clientId, loanOfficer.getId())
                .orElseThrow(()->new ClientNotFoundException(clientId)));
    }

    public List<ClientResponseDto> getMyClients(UUID id, boolean includeDeactivated) {
        LoanOfficer loanOfficer = loanOfficerService.findProfileOf(id);
        List<Client> clients = includeDeactivated
                ? clientRepository.findAllByLoanOfficerId(loanOfficer.getId())
                : clientRepository.findAllByLoanOfficerIdAndDeletedAtIsNull(loanOfficer.getId());
        return clients.stream().map(this::returnClientResponseDto).toList();
    }

    @Transactional
    public ClientResponseDto updateClient(UUID clientId, UUID userId, ClientRequestDto clientRequestDto) {
        LoanOfficer loanOfficer = loanOfficerService.findProfileOf(userId);
        Client client = clientRepository.findByIdAndLoanOfficerIdAndDeletedAtIsNull(clientId, loanOfficer.getId())
                .orElseThrow(() -> new ClientNotFoundException(clientId));

        String email = clientRequestDto.email().trim().toLowerCase();
        if (!email.equals(client.getEmail())
                && clientRepository.existsByLoanOfficerIdAndEmailAndDeletedAtIsNull(loanOfficer.getId(), email)) {
            throw new ClientEmailAlreadyExistsException(email);
        }

        applyDetails(client, clientRequestDto, email);
        Client saved = clientRepository.save(client);

        return returnClientResponseDto(saved);
    }

    /** Soft delete: the client becomes read-only and leaves the default list, but its data is kept. */
    @Transactional
    public void deleteClient(UUID clientId, UUID userId) {
        LoanOfficer loanOfficer = loanOfficerService.findProfileOf(userId);
        Client client = clientRepository.findByIdAndLoanOfficerIdAndDeletedAtIsNull(clientId, loanOfficer.getId())
                .orElseThrow(() -> new ClientNotFoundException(clientId));
        client.setDeletedAt(LocalDateTime.now());
    }

    private void applyDetails(Client client, ClientRequestDto request, String email) {
        client.setFirstName(request.firstName());
        client.setLastName(request.lastName());
        client.setEmail(email);
        client.setPhone(PhoneNumbers.normalizeOrThrow(request.phone()));
        client.setSsnLast4(request.ssnLast4());
        client.setAddress(AddressMapper.toEntity(request.address()));
        client.setLoanNumber(blankToNull(request.loanNumber()));
        client.setLender(blankToNull(request.lender()));
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private ClientResponseDto returnClientResponseDto(Client client) {
        return new ClientResponseDto(
                client.getId(),
                client.getEmail(),
                client.getFirstName(),
                client.getLastName(),
                client.getPhone(),
                client.getServiceStatus(),
                client.getCreatedAt(),
                client.getSsnLast4(),
                AddressMapper.toAddressResponseDto(client.getAddress()),
                client.getLoanNumber(),
                client.getLender(),
                client.getDeletedAt()
        );
    }
}
