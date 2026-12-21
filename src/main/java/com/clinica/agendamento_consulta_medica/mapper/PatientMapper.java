package com.clinica.agendamento_consulta_medica.mapper;
import com.clinica.agendamento_consulta_medica.dto.request.PatientRequest;
import com.clinica.agendamento_consulta_medica.dto.response.PatientResponse;
import com.clinica.agendamento_consulta_medica.entity.Patient;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PatientMapper {

    @Mapping(target = "patientId", ignore = true)
    Patient toEntity(PatientRequest patientRequest);

    PatientResponse toResponse(Patient patient);

}
