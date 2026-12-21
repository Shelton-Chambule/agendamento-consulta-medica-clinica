package com.clinica.agendamento_consulta_medica.mapper;
import com.clinica.agendamento_consulta_medica.dto.response.PrescriptionResponse;
import com.clinica.agendamento_consulta_medica.entity.Prescription;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PrescriptionMapper {

     PrescriptionResponse toResponse(Prescription prescription);

}
