package com.clinica.agendamento_consulta_medica.dto.response;
import com.clinica.agendamento_consulta_medica.entity.Account;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class AccountResponse {

    private Long id;
    private String login;

    public AccountResponse(Account account) {
        this.id = account.getId();
        this.login = account.getLogin();
    }
}
