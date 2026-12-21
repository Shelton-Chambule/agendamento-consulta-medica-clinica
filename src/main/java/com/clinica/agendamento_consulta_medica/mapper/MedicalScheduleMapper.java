package com.clinica.agendamento_consulta_medica.mapper;
import com.clinica.agendamento_consulta_medica.dto.response.MedicalSheduleResponse;
import com.clinica.agendamento_consulta_medica.entity.MedicalSchedule;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MedicalScheduleMapper {

     @org.mapstruct.Mapping(source = "doctor.doctorId", target = "doctorId")
     MedicalSheduleResponse toResponse(MedicalSchedule medicalSchedule);

}
