package com.clinica.agendamento_consulta_medica.mapper;
import com.clinica.agendamento_consulta_medica.dto.response.HistoryPatientResponse;
import com.clinica.agendamento_consulta_medica.entity.HistoryPatient;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface HistoryPatientMapper {

    @org.mapstruct.Mapping(source = "id", target = "historyId")
    @org.mapstruct.Mapping(source = "consultation.patient.patientId", target = "patientId")
    @org.mapstruct.Mapping(source = "consultation.patient.name", target = "namePatient")
    @org.mapstruct.Mapping(source = "consultation.startTime", target = "statTime")
    @org.mapstruct.Mapping(source = "consultation.date", target = "date")
    @org.mapstruct.Mapping(source = "consultation.duration", target = "duration")
    HistoryPatientResponse toResponse(HistoryPatient historyPatient);
}
