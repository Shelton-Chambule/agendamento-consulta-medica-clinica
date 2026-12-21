package com.clinica.agendamento_consulta_medica.service;
import com.clinica.agendamento_consulta_medica.dto.response.ConsultationResponse;
import com.clinica.agendamento_consulta_medica.entity.Account;
import com.clinica.agendamento_consulta_medica.entity.Consultation;
import com.clinica.agendamento_consulta_medica.entity.Doctor;
import com.clinica.agendamento_consulta_medica.entity.Patient;
import com.clinica.agendamento_consulta_medica.entity.enums.AccountRole;
import com.clinica.agendamento_consulta_medica.entity.enums.StatusConsultation;
import com.clinica.agendamento_consulta_medica.mapper.ConsultationMapper;
import com.clinica.agendamento_consulta_medica.repository.ConsultationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProcessConsultationServiceTest {

    @Mock
    private Authentication authentication;

    @Mock
    private ConsultationMapper consultationMapper;

    @Mock
    private ConsultationRepository consultationRepository;

    @InjectMocks
    private ProcessConsultationService processConsultationService;

    @InjectMocks
    private HistoryPatientService historyPatientService;

    private Consultation consultation;

    private Doctor doctor;

    private Patient patient;

    private ConsultationResponse consultationResponse;

    @BeforeEach
    void setUp(){

        Account account = new Account(1L,"chambule@gmail.com", "1234", AccountRole.DOCTOR);

        patient = new Patient(1L, "Shelton", "873307789", LocalDate.of(2004, 7, 8));

        doctor = new Doctor(1L, "Belga", "856109976",account);

        consultation = new Consultation();
        consultation.setId(1L);
        consultation.setMoment(LocalDateTime.now());
        consultation.setDate(LocalDate.of(2026, 12, 11));
        consultation.setStartTime(LocalTime.of(15, 30));
        consultation.setDuration(Duration.ofMinutes(45));
        consultation.setConsultationDescription("Dor de cabeca de uma patient!");
        consultation.setDoctor(doctor);
        consultation.setStatusConsultation(StatusConsultation.WAITING);
        consultation.setPatient(patient);

        consultationResponse = new ConsultationResponse(1L, LocalDateTime.now(), LocalDate.of(2026, 12, 11), LocalTime.of(15, 30), Duration.ofMinutes(45), "Dor de cabeca de uma patient", 1L, 1L, StatusConsultation.CONFIRMED);

    }
    @Test @DisplayName("Should process consultation when status consultation waiting")
    void shouldProcessConsultationWaiting(){

        Account accountDoctor = new Account();
        accountDoctor.setId(1L);
        accountDoctor.setLogin("doctor@gmail.com");
        accountDoctor.setPassword("123456");
        accountDoctor.setAccountRole(AccountRole.DOCTOR);
        doctor.setAccount(accountDoctor);

        when(consultationRepository.findById(1L)).thenReturn(Optional.of(consultation));
        when(authentication.getName()).thenReturn("doctor@gmail.com");
        when(consultationRepository.save(consultation)).thenReturn(consultation);
        when(consultationMapper.toResponse(consultation)).thenReturn(consultationResponse);

        ConsultationResponse response = processConsultationService.processConsultationWaiting(1L, authentication);

        assertNotNull(response);
        assertEquals(StatusConsultation.CONFIRMED, response.getStatusConsultation());

    }

}