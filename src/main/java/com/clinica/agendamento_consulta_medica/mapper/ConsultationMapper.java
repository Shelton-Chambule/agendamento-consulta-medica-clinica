package com.clinica.agendamento_consulta_medica.mapper;
import com.clinica.agendamento_consulta_medica.dto.request.ConsultationRequest;
import com.clinica.agendamento_consulta_medica.dto.response.ConsultationResponse;
import com.clinica.agendamento_consulta_medica.entity.Consultation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ConsultationMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "doctor", ignore = true)
    @Mapping(target = "patient", ignore = true)
    @Mapping(target = "revenue", ignore = true)
    @Mapping(target = "historyPatient", ignore = true)
    Consultation toEntity(ConsultationRequest consultationRequest);

    @Mapping(source = "id", target = "id")
    @Mapping(source = "doctor.doctorId", target = "doctor")
    @Mapping(source = "patient.patientId", target = "patient")
    ConsultationResponse toResponse(Consultation consultation);
}
