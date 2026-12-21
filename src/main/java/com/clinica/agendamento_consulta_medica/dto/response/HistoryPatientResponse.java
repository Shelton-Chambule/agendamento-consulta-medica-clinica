package com.clinica.agendamento_consulta_medica.dto.response;
import com.clinica.agendamento_consulta_medica.entity.HistoryPatient;
import com.clinica.agendamento_consulta_medica.entity.enums.StatusConsultation;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class HistoryPatientResponse {

    private Long historyId;
    private Long patientId;
    private String namePatient;
    private LocalTime statTime;
    private LocalDate date;
    private Duration duration;
    private StatusConsultation statusConsultation;

    public HistoryPatientResponse(HistoryPatient historyPatient) {
        historyId = historyPatient.getId();
        statTime = historyPatient.getConsultation().getStartTime();
        duration = historyPatient.getConsultation().getDuration();
        date = historyPatient.getConsultation().getDate();
        statusConsultation  = historyPatient.getStatusConsultation();
    }
}
