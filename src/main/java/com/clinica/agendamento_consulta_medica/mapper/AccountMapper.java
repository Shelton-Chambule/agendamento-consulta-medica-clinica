package com.clinica.agendamento_consulta_medica.mapper;
import com.clinica.agendamento_consulta_medica.dto.request.AccountRequest;
import com.clinica.agendamento_consulta_medica.dto.response.AccountResponse;
import com.clinica.agendamento_consulta_medica.entity.Account;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AccountMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "accountRole", ignore = true)
    Account toEntity(AccountRequest accountRequest);

    AccountResponse toResponse(Account account);
}