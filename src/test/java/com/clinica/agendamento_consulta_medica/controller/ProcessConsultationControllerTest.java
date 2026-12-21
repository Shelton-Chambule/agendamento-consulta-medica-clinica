package com.clinica.agendamento_consulta_medica.controller;
import com.clinica.agendamento_consulta_medica.dto.request.ConsultationRequest;
import com.clinica.agendamento_consulta_medica.dto.response.ConsultationResponse;
import com.clinica.agendamento_consulta_medica.entity.enums.StatusConsultation;
import com.clinica.agendamento_consulta_medica.service.ProcessConsultationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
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
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class ProcessConsultationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProcessConsultationService processConsultationService;

    @Autowired
    private ObjectMapper objectMapper;

    private Authentication authentication;

    private ConsultationResponse consultationResponse;

    private ConsultationRequest consultationRequest;

    @BeforeEach
    void setUp(){

        consultationRequest = new ConsultationRequest(LocalDateTime.now(), LocalDate.of(2026, 12, 16), LocalTime.of(15, 30), Duration.ofMinutes(45), "Dor de cabeca", 1L);

        authentication = new UsernamePasswordAuthenticationToken("belga@gmail.com", null, List.of(new SimpleGrantedAuthority("ROLE_DOCTOR")));

        consultationResponse = new ConsultationResponse(1L, LocalDateTime.now(), LocalDate.of(2026, 12, 16), LocalTime.of(15, 30), Duration.ofMinutes(45), "Dor de cabeca", 1L, 1L, StatusConsultation.WAITING);
    }
    @Test
    void shouldProcessConsultationWaiting() throws Exception {

        when(processConsultationService.processConsultationWaiting(1L,authentication)).thenReturn(consultationResponse);

        mockMvc.perform(post("/process/1/waiting")
                .principal(authentication)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(objectMapper.writeValueAsString(consultationRequest)))
                .andExpect(status().isOk());
    }

    @Test
    void shouldProcessConsultationConfirmed() throws Exception {

        when(processConsultationService.processConsultationConfirmed(1L,authentication)).thenReturn(consultationResponse);

        mockMvc.perform(post("/process/1/confirmed")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(consultationRequest)))
                .andExpect(status().isOk());
    }

    @Test
    void shouldProcessConsultationSchedule() throws Exception {

        when(processConsultationService.processConsultationScheduled(1L,authentication)).thenReturn(consultationResponse);

        mockMvc.perform(post("/process/1/scheduled")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(consultationRequest)))
                .andExpect(status().isOk());
    }

    @Test
    void shouldProcessConsultationCanceled() throws Exception {

        when(processConsultationService.processConsultationWaiting(1L,authentication)).thenReturn(consultationResponse);

        mockMvc.perform(post("/process/1/canceled")
                        .principal(authentication)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(consultationRequest)))
                .andExpect(status().isOk());
    }

}