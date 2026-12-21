package com.clinica.agendamento_consulta_medica.mapper;
import com.clinica.agendamento_consulta_medica.dto.request.DoctorRequest;
import com.clinica.agendamento_consulta_medica.dto.response.DoctorResponse;
import com.clinica.agendamento_consulta_medica.entity.Doctor;
import com.clinica.agendamento_consulta_medica.entity.Specialty;
import com.clinica.agendamento_consulta_medica.entity.MedicalSchedule;
import com.clinica.agendamento_consulta_medica.dto.request.MedicalScheduleRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DoctorMapper {

     @Mapping(target = "doctorId", ignore = true)
     @Mapping(target = "account", ignore = true)
     @Mapping(target = "specialties", ignore = true)
     @Mapping(target = "consultations", ignore = true)
     @Mapping(target = "medicalSchedules", ignore = true)
     Doctor toEntity(DoctorRequest doctorRequest);

     @Mapping(source = "doctorId", target = "id")
     @Mapping(source = "account.login", target = "login")
     @Mapping(source = "specialties", target = "specialtyDto")
     @Mapping(source = "medicalSchedules", target = "medicalSchedule")
     DoctorResponse toResponse(Doctor doctor);

     default String toSpecialtyName(Specialty specialty) {
         return specialty == null ? null : specialty.getName();
     }

     @Mapping(source = "doctor.doctorId", target = "doctorId")
     MedicalScheduleRequest toRequest(MedicalSchedule medicalSchedule);
}
