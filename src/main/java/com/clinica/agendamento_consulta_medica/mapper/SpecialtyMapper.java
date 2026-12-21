package com.clinica.agendamento_consulta_medica.mapper;
import com.clinica.agendamento_consulta_medica.dto.response.SpecialtyResponse;
import com.clinica.agendamento_consulta_medica.entity.Specialty;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SpecialtyMapper {

     SpecialtyResponse toResponse(Specialty specialty);
}
