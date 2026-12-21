package com.clinica.agendamento_consulta_medica.controller;
import com.clinica.agendamento_consulta_medica.dto.request.ConsultationRequest;
import com.clinica.agendamento_consulta_medica.dto.response.ConsultationResponse;
import com.clinica.agendamento_consulta_medica.entity.Account;
import com.clinica.agendamento_consulta_medica.entity.Consultation;
import com.clinica.agendamento_consulta_medica.entity.Doctor;
import com.clinica.agendamento_consulta_medica.entity.Patient;
import com.clinica.agendamento_consulta_medica.entity.enums.AccountRole;
import com.clinica.agendamento_consulta_medica.entity.enums.StatusConsultation;
import com.clinica.agendamento_consulta_medica.service.ConsultationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class ConsultationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConsultationService consultationService;

    private ConsultationResponse consultationResponse;

    private ConsultationRequest consultationRequest;

    @Autowired
    private ObjectMapper objectMapper;

    private Authentication authentication;

    private Doctor doctor;

    private Patient patient;

    @BeforeEach
    void setUp() {
        Account account = new Account(1L,"chambule@gmail.com", "1234", AccountRole.DOCTOR);

        authentication = new UsernamePasswordAuthenticationToken("belga@gmail.com", null, List.of(new SimpleGrantedAuthority("ROLE_PATIENT")));

        patient = new Patient(1L, "Shelton", "873307789", LocalDate.of(2004, 7, 8));

        doctor = new Doctor(1L, "Belga", "856109976",account);

        consultationRequest = new ConsultationRequest(LocalDateTime.now(), LocalDate.of(2026, 12, 16), LocalTime.of(15, 30), Duration.ofMinutes(45), "Dor de cabeca", 1L);

        consultationResponse = new ConsultationResponse(1L, LocalDateTime.now(), LocalDate.of(2026, 12, 16), LocalTime.of(15, 30), Duration.ofMinutes(45), "Dor de cabeca", 1L, 1L, StatusConsultation.WAITING);

    }

    @Test
    @DisplayName("Should create consultation and should return httpStatus code 201")
    void shouldCreateConsultationWithSuccessfully() throws Exception {

        when(consultationService.createConsultation(any(ConsultationRequest.class))).thenReturn(consultationResponse);

        mockMvc.perform(post("/consultations/save")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(consultationRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON_VALUE));

        verify(consultationService, times(1)).createConsultation(any(ConsultationRequest.class));
    }

    @Test
    void findAll_shouldFindAllWithPage() throws Exception {

        Pageable pageable = PageRequest.of(0, 20);

        ConsultationResponse consultationSaved = new ConsultationResponse();
        consultationSaved.setId(1L);
        consultationSaved.setMoment(LocalDateTime.now());
        consultationSaved.setDate(LocalDate.of(2026, 12, 11));
        consultationSaved.setStartTime(LocalTime.of(15, 30));
        consultationSaved.setDuration(Duration.ofMinutes(45));
        consultationSaved.setDescriptionConsultation("Dor de cabeca");
        consultationSaved.setDoctor(1L);
        consultationSaved.setStatusConsultation(StatusConsultation.WAITING);
        consultationSaved.setPatient(1L);

        List<ConsultationResponse> consultationList = List.of(consultationSaved);

        Page<ConsultationResponse> consultationResponsePage = new PageImpl<>(consultationList, pageable, consultationList.size());

        when(consultationService.findAllConsultation(pageable)).thenReturn(consultationResponsePage);

        mockMvc.perform(get("/consultations/getAll")
                        .principal(authentication))
                .andExpect(status().isOk());

        verify(consultationService, times(1)).findAllConsultation(pageable);
    }


    @Test
    void findById_shouldFindByIdConsultation() throws Exception {

        when(consultationService.findByIdConsultation(1L, authentication)).thenReturn(consultationResponse);

        mockMvc.perform(get("/consultations/{id}", 1).principal(authentication))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.statusConsultation", is("WAITING")));

        verify(consultationService, times(1)).findByIdConsultation(1L, authentication);
    }

    @Test
    void delete_shouldDeleteByIdConsultation() throws Exception {

        mockMvc.perform(delete("/consultations/{id}", 1).principal(authentication))
                .andExpect(status().isNoContent());

        verify(consultationService, times(1)).deleteConsultationById(1L, authentication);
    }

    @Test
    void updateConsultation_shouldUpdateConsultation() throws Exception {

        ConsultationRequest consultationRequest = new ConsultationRequest(LocalDateTime.now(), LocalDate.of(2026, 12, 16), LocalTime.of(15, 30), Duration.ofMinutes(45), "Dor de cabeca", 1L);

        ConsultationResponse consultationResponse = new ConsultationResponse(1L, LocalDateTime.now(), LocalDate.of(2026, 12, 16), LocalTime.of(15, 30), Duration.ofMinutes(45), "Dor de cabeca", 1L, 1L, StatusConsultation.WAITING);

        when(consultationService.updateConsultation(eq(1L), any(ConsultationRequest.class), any())).thenReturn(consultationResponse);

        mockMvc.perform(put("/consultations/{id}", 1L)
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(consultationRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON_VALUE));

        verify(consultationService, times(1)).updateConsultation(eq(1L), any(ConsultationRequest.class), any());
    }

    @Test
    void update_notShouldUpdateConsultation() throws Exception {

        ConsultationRequest consultationRequest = new ConsultationRequest(LocalDateTime.now(), LocalDate.of(2026, 12, 16), LocalTime.of(15, 30), Duration.ofMinutes(45), "", 1L);

        mockMvc.perform(put("/consultations/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(consultationRequest)))
                        .andExpect(status().isUnprocessableEntity());

        verify(consultationService, never()).updateConsultation(any(), any(), any());
    }
}