package com.clinica.agendamento_consulta_medica.dto.request;
import com.clinica.agendamento_consulta_medica.entity.Account;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class AccountRequest {

    @NotBlank
    @JsonProperty(required = true)
    @Email(message = "Login must be a valid email address.")
    private String login;

    @NotBlank
    @JsonProperty(required = true)
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z\\d]).{8,}$", message = "Password must contain uppercase and lowercase letters, a number, and a special character.")
    private String password;

    public AccountRequest(Account account) {
        this.login = account.getLogin();
        this.password = account.getPassword();
    }
}
