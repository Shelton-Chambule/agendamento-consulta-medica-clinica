package com.clinica.agendamento_consulta_medica.service;
import com.clinica.agendamento_consulta_medica.dto.request.ConsultationRequest;
import com.clinica.agendamento_consulta_medica.dto.response.ConsultationResponse;
import com.clinica.agendamento_consulta_medica.dto.response.HistoryPatientResponse;
import com.clinica.agendamento_consulta_medica.entity.Account;
import com.clinica.agendamento_consulta_medica.entity.Consultation;
import com.clinica.agendamento_consulta_medica.entity.Doctor;
import com.clinica.agendamento_consulta_medica.entity.Patient;
import com.clinica.agendamento_consulta_medica.entity.enums.AccountRole;
import com.clinica.agendamento_consulta_medica.entity.enums.StatusConsultation;
import com.clinica.agendamento_consulta_medica.exception.ProcessConsultation;
import com.clinica.agendamento_consulta_medica.mapper.ConsultationMapper;
import com.clinica.agendamento_consulta_medica.repository.ConsultationRepository;
import com.clinica.agendamento_consulta_medica.repository.DoctorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConsultationServiceTest {

    @Mock
    private ConsultationRepository consultationRepository;

    @InjectMocks
    private ConsultationService consultationService;

    @Mock
    private ConsultationMapper consultationMapper;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private HistoryPatientService historyPatientService;

    @Mock
    CurrentUserService currentUserService;

    @Mock
    private Authentication authentication;

    private Consultation consultationSaved;

    private Consultation entity;

    private ConsultationRequest consultationRequest;

    private HistoryPatientResponse historyPatientResponse;

    private ConsultationResponse consultationResponse;

    private Doctor doctor;

    private Patient patient;

    @BeforeEach
    void setUp() {

        Account account = new Account(1L,"chambule@gmail.com", "1234", AccountRole.DOCTOR);

        patient = new Patient(1L, "Shelton", "873307789", LocalDate.of(2004, 7, 8));

        doctor = new Doctor(1L, "Belga", "856109976",account);

        entity = new Consultation();
        entity.setMoment(LocalDateTime.now());
        entity.setDate(LocalDate.of(2026, 12, 11));
        entity.setStartTime(LocalTime.of(15, 30));
        entity.setDuration(Duration.ofMinutes(45));
        entity.setConsultationDescription("Dor de cabeca de uma patient!");
        entity.setDoctor(doctor);
        entity.setStatusConsultation(StatusConsultation.SCHEDULED);
        entity.setPatient(patient);

        consultationSaved = new Consultation();
        consultationSaved.setId(1L);
        consultationSaved.setMoment(LocalDateTime.now());
        consultationSaved.setDate(LocalDate.of(2026, 12, 11));
        consultationSaved.setStartTime(LocalTime.of(15, 30));
        consultationSaved.setDuration(Duration.ofMinutes(45));
        consultationSaved.setConsultationDescription("Dor de cabeca de uma patient!");
        consultationSaved.setDoctor(doctor);
        consultationSaved.setStatusConsultation(StatusConsultation.WAITING);
        consultationSaved.setPatient(patient);

        consultationRequest = new ConsultationRequest();
        consultationRequest.setDate(LocalDate.of(2026, 12, 11));
        consultationRequest.setStartTime(LocalTime.of(15, 30));
        consultationRequest.setDuration(Duration.ofMinutes(45));
        consultationRequest.setConsultationDescription("Dor de cabeca de uma patient!");
        consultationRequest.setDoctor(1L);

        consultationResponse = new ConsultationResponse(1L, LocalDateTime.now(), LocalDate.of(2026, 12, 11), LocalTime.of(15, 30), Duration.ofMinutes(45), "Dor de cabeca de uma patient", 1L, 1L, StatusConsultation.WAITING);

        historyPatientResponse = new HistoryPatientResponse(1L, 1L, "Shelton", LocalTime.now(), LocalDate.now(), Duration.ofMinutes(45), StatusConsultation.SCHEDULED);
    }

    @Test
    @DisplayName("Should create consultationSaved successfully")
    void shouldCreateConsultationSuccessfully() {

        Account account = new Account(1L, "chambule@gmail.com", "1234Chambule", AccountRole.PATIENT);
        account.setPatient(patient);
        patient.setAccount(account);

        when(currentUserService.getCurrentUser()).thenReturn(account);
        when(doctorRepository.findByIdWithLock(1L)).thenReturn(Optional.of(doctor));
        when(consultationMapper.toEntity(consultationRequest)).thenReturn(entity);
        when(consultationRepository.save(entity)).thenReturn(consultationSaved);
        when(historyPatientService.save(consultationSaved)).thenReturn(historyPatientResponse);
        when(consultationMapper.toResponse(consultationSaved)).thenReturn(consultationResponse);

        ConsultationResponse result = consultationService.createConsultation(consultationRequest);

        assertEquals(1L, result.getDoctor());
        assertEquals(1L, result.getPatient());
        assertEquals(StatusConsultation.SCHEDULED, result.getStatusConsultation());

        verify(consultationRepository, times(1)).save(entity);
        verify(historyPatientService, times(1)).save(consultationSaved);
    }


    @Test
    @DisplayName("Should find all consultation with page")
    void shouldFindAllConsultation() {

        Pageable pageable = PageRequest.of(0, 10);

        List<Consultation> consultationList = List.of(consultationSaved);

        Page<Consultation> consultationPage = new PageImpl<>(consultationList, pageable, consultationList.size());

        when(consultationRepository.findAll(pageable)).thenReturn(consultationPage);
        when(consultationMapper.toResponse(consultationSaved)).thenReturn(consultationResponse);

        Page<ConsultationResponse> result = consultationService.findAllConsultation(pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().get(0).getId());
        assertEquals(1, result.getContent().size());

        verify(consultationRepository, times(1)).findAll(pageable);

    }

    @Test
    @DisplayName("Should return consultation")
    void shouldFindByIdConsultation() {

        Account accountPatient = new Account();
        accountPatient.setLogin("belga@gmail.com");
        accountPatient.setPassword("12345");
        accountPatient.setAccountRole(AccountRole.PATIENT);
        patient.setAccount(accountPatient);

        Account accountDoctor = new Account();
        accountDoctor.setLogin("januario@gmail.com");
        accountDoctor.setPassword("12345");
        accountDoctor.setAccountRole(AccountRole.DOCTOR);
        doctor.setAccount(accountDoctor);

        when(consultationRepository.findById(1L)).thenReturn(Optional.of(consultationSaved));
        when(authentication.getName()).thenReturn("belga@gmail.com");
        when(consultationMapper.toResponse(consultationSaved)).thenReturn(consultationResponse);

        ConsultationResponse response = consultationService.findByIdConsultation(1L, authentication);

        assertEquals(1L, response.getId());

        verify(consultationRepository, times(1)).findById(1L);

    }

    @Test
    @DisplayName("Should delete consultation with id")
    void shouldDeleteConsultation() {

        Account accountPatient = new Account();
        accountPatient.setLogin("belga@gmail.com");
        accountPatient.setPassword("12345");
        accountPatient.setAccountRole(AccountRole.PATIENT);
        patient.setAccount(accountPatient);

        when(consultationRepository.findById(1L)).thenReturn(Optional.of(consultationSaved));
        when(authentication.getName()).thenReturn("belga@gmail.com");

        assertDoesNotThrow(() -> consultationService.deleteConsultationById(1L, authentication));

        verify(consultationRepository, times(1)).delete(any());
    }

    @Test
    void shouldNotDeleteWhenStatusConsultationSchedule() {

        Account accountPatient = new Account();
        accountPatient.setLogin("belga@gmail.com");
        accountPatient.setPassword("12345");
        accountPatient.setAccountRole(AccountRole.PATIENT);
        patient.setAccount(accountPatient);

        when(consultationRepository.findById(1L)).thenReturn(Optional.of(consultationSaved));
        when(authentication.getName()).thenReturn("belga@gmail.com");

        assertThrows(ProcessConsultation.class, () -> consultationService.deleteConsultationById(1L, authentication));

        verify(consultationRepository, never()).delete(any());
    }

    @Test
    void update_shouldUpdateConsultationWithIdConsultationExist(){

        Account accountPatient = new Account();
        accountPatient.setLogin("belga@gmail.com");
        accountPatient.setPassword("12345");
        accountPatient.setAccountRole(AccountRole.PATIENT);
        patient.setAccount(accountPatient);

        Consultation consultationSaved = new Consultation();
        consultationSaved.setId(1L);
        consultationSaved.setMoment(LocalDateTime.now());
        consultationSaved.setDate(LocalDate.of(2026, 12, 11));
        consultationSaved.setStartTime(LocalTime.of(15, 30));
        consultationSaved.setDuration(Duration.ofMinutes(45));
        consultationSaved.setConsultationDescription("Dor de cabeca de uma patient!");
        consultationSaved.setDoctor(doctor);
        consultationSaved.setStatusConsultation(StatusConsultation.WAITING);
        consultationSaved.setPatient(patient);

        when(consultationRepository.findById(1L)).thenReturn(Optional.of(consultationSaved));
        when(authentication.getName()).thenReturn("belga@gmail.com");
        when(doctorRepository.findByIdWithLock(1L)).thenReturn(Optional.of(doctor));
        when(consultationRepository.save(any(Consultation.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(consultationMapper.toResponse(consultationSaved)).thenReturn(consultationResponse);

        ConsultationResponse result = consultationService.updateConsultation(1L, consultationRequest, authentication);

        assertEquals(1L, result.getId());
        assertEquals(StatusConsultation.WAITING, result.getStatusConsultation());

        verify(consultationRepository, times(1)).save(consultationSaved);
    }



}