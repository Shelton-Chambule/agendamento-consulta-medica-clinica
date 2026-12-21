package com.clinica.agendamento_consulta_medica.service;
import com.clinica.agendamento_consulta_medica.dto.request.AccountRequest;
import com.clinica.agendamento_consulta_medica.dto.response.AccountResponse;
import com.clinica.agendamento_consulta_medica.entity.Account;
import com.clinica.agendamento_consulta_medica.entity.enums.AccountRole;
import com.clinica.agendamento_consulta_medica.exception.UniqueLoginException;
import com.clinica.agendamento_consulta_medica.mapper.AccountMapper;
import com.clinica.agendamento_consulta_medica.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AccountMapper accountMapper;

    @Mock
    private CurrentUserService currentUserService;

    @Mock
    private Authentication authentication;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AccountService accountService;

    private AccountRequest request;

    private Account account;

    private AccountResponse accountResponse;

    private Account accountSaved;

    @BeforeEach
    void setUp() {

        authentication = new UsernamePasswordAuthenticationToken("admin@gmail.com", null, List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

        request = new AccountRequest("chambule@gmail.com", "87307789");

        accountResponse = new AccountResponse(1L, "chambule@gmail.com");

        account = new Account();
        account.setLogin("chambule@gmail.com");
        account.setPassword("87307789");

        accountSaved = new Account();
        accountSaved.setId(1L);
        accountSaved.setLogin("chambule@gmail.com");
        accountSaved.setPassword("87307789");
        accountSaved.setAccountRole(AccountRole.ADMIN);
    }

    @Test
    void shouldCreateAccountAdminWhenAuthentication() {

        when(accountRepository.existsByLogin("chambule@gmail.com")).thenReturn(false);
        when(accountMapper.toEntity(request)).thenReturn(account);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encode-password");
        when(accountRepository.save(account)).thenReturn(accountSaved);
        when(accountMapper.toResponse(accountSaved)).thenReturn(accountResponse);

        AccountResponse response = accountService.createAccountAdmin(request, authentication);

        assertEquals(1L, response.getId());
        assertEquals("chambule@gmail.com", response.getLogin());

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository).save(captor.capture());

    }

    @Test
    void shouldThrowExceptionWhenAlreadyLogin(){

        when(accountRepository.existsByLogin("chambule@gmail.com")).thenReturn(true);

        assertThrows(UniqueLoginException.class, () -> accountService.createAccountAdmin(request, authentication));

        verify(accountRepository, never()).save(accountSaved);
    }

    @Test
    void shouldUpdateAccount(){

        Account accountExisting = new Account();
        accountExisting.setId(1L);
        accountExisting.setLogin("chambule@gmail.com");
        accountExisting.setPassword("1234");
        accountExisting.setAccountRole(AccountRole.ADMIN);

        Account accountSaved = new Account();
        accountSaved.setId(1L);
        accountSaved.setLogin("chambule@gmail.com");
        accountSaved.setPassword("87307789");
        accountSaved.setAccountRole(AccountRole.ADMIN);

        Account account = new Account();
        account.setId(1L);
        accountSaved.setLogin("chambule@gmail.com");
        accountSaved.setPassword("87307789");
        accountSaved.setAccountRole(AccountRole.ADMIN);

        when(accountRepository.findById(accountExisting.getId())).thenReturn(Optional.of(accountExisting));
        when(currentUserService.getCurrentUser()).thenReturn(accountExisting);
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encode-password");
        when(accountRepository.save(account)).thenReturn(accountSaved);
        when(accountMapper.toResponse(accountSaved)).thenReturn(accountResponse);

        AccountResponse response = accountService.updateAccount(1L, request);

        assertEquals(1, response.getId());
        assertEquals("chambule@gmail.com", response.getLogin());

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository).save(captor.capture());
    }




}