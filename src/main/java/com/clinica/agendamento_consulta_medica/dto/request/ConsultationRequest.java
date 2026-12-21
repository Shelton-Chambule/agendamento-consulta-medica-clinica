package com.clinica.agendamento_consulta_medica.dto.request;
import com.clinica.agendamento_consulta_medica.entity.Consultation;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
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
public class ConsultationRequest {

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
    private LocalDateTime moment;

    @JsonFormat(pattern ="yyyy-MM-dd")
    @NotNull(message = "date not can be null")
    @FutureOrPresent(message = "The appointment date cannot be in the past.")
    private LocalDate date;

    @JsonFormat(pattern = "HH:mm:ss")
    @JsonProperty(required = true)
    @NotNull(message = "the starTime not can be null")
    private LocalTime startTime;

    @NotNull(message = "the duration not can be null")
    private Duration duration;

    @NotBlank
    private String consultationDescription;

    @Positive(message = "The value not can negative")
    @NotNull(message = "the id doctor not can be null")
    private Long doctor;

    public ConsultationRequest(Consultation consultation) {
        moment = consultation.getMoment();
        date = consultation.getDate();
        startTime = consultation.getStartTime();
        duration = consultation.getDuration();
        consultationDescription = consultation.getConsultationDescription();
        doctor = consultation.getDoctor().getDoctorId();
    }
}
