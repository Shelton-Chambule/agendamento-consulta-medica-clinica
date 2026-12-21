package com.clinica.agendamento_consulta_medica.controller;
import com.clinica.agendamento_consulta_medica.dto.request.AccountRequest;
import com.clinica.agendamento_consulta_medica.dto.response.AccountResponse;
import com.clinica.agendamento_consulta_medica.dto.response.TokenResponse;
import com.clinica.agendamento_consulta_medica.entity.Account;
import com.clinica.agendamento_consulta_medica.service.AccountService;
import com.clinica.agendamento_consulta_medica.service.TokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/accounts")
@RequiredArgsConstructor
public class AccountAuthenticationController {

    private final TokenService tokenService;
    private final AuthenticationManager authenticationManager;
    private final AccountService accountService;

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login (@Valid @RequestBody Account account){
        log.info("Receiving login request for user: {}", account.getLogin());
        var authentication = authenticationManager.authenticate(new  UsernamePasswordAuthenticationToken(account.getLogin(), account.getPassword()));
        var token = tokenService.generatedToken( (Account) authentication.getPrincipal());
        return ResponseEntity.status(HttpStatus.OK).body(new TokenResponse(token));
    }

    @PostMapping("/register/admin")
    public  ResponseEntity<AccountResponse> createAccountAdmin(@Valid @RequestBody AccountRequest request, Authentication authentication) {
        log.info("Receiving request to create admin account: {}", request);
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.createAccountAdmin(request,authentication));
    }

    @PutMapping("/{accountId}")
    public ResponseEntity<AccountResponse> updateAccount(@PathVariable Long accountId, @Valid @RequestBody AccountRequest request){
        log.info("Receiving request to update account: {}", request);
        return ResponseEntity.status(HttpStatus.OK).body(accountService.updateAccount(accountId, request));
    }
}