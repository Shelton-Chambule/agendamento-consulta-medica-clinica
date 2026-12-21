package com.clinica.agendamento_consulta_medica.dto.response;
import com.clinica.agendamento_consulta_medica.entity.Consultation;
import com.clinica.agendamento_consulta_medica.entity.enums.StatusConsultation;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ConsultationResponse {

    private Long id;
    private LocalDateTime moment;
    private LocalDate date;
    private LocalTime startTime;
    private Duration duration;
    private String descriptionConsultation;
    private Long patient;
    private Long doctor;
    private StatusConsultation statusConsultation;

    public ConsultationResponse(Consultation consultation) {
        id = consultation.getId();
        this.moment  = consultation.getMoment();
        this.date =consultation.getDate() ;
        this.startTime = consultation.getStartTime();
        this.duration = consultation.getDuration();
        this.descriptionConsultation = consultation.getConsultationDescription();
        this.patient = consultation.getPatient().getPatientId();
        this.doctor = consultation.getDoctor().getDoctorId();
        this.statusConsultation =  consultation.getStatusConsultation();
    }
}
