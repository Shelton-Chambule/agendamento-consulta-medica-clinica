package com.clinica.agendamento_consulta_medica.controller;
import com.clinica.agendamento_consulta_medica.dto.request.PatientRequest;
import com.clinica.agendamento_consulta_medica.dto.response.PatientResponse;
import com.clinica.agendamento_consulta_medica.entity.Account;
import com.clinica.agendamento_consulta_medica.entity.Patient;
import com.clinica.agendamento_consulta_medica.entity.enums.AccountRole;
import com.clinica.agendamento_consulta_medica.service.PatientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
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
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc(addFilters = false)
class PatientControllerTest {

    @MockitoBean
    private PatientService patientService;

    @Autowired
    private MockMvc mockMvc;

    private Patient patient;

    private PatientRequest patientRequest;

    private Account account;

    private PatientResponse patientResponse;

    private Authentication authentication;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {

        authentication = new UsernamePasswordAuthenticationToken("shelton@gmail.com", null, List.of(new SimpleGrantedAuthority("ROLE_PATIENT")));
        account = new Account(1L, "shelton@gmail.com", "12345Chambule@#$", AccountRole.PATIENT);

        patientRequest = new PatientRequest("Shelton", "shelton@gmail.com", "12345678Chambule@#$", "873307789", LocalDate.of(2004, 8, 8));

        patientResponse = new PatientResponse(1L, "Shelton", "873307789", LocalDate.of(2004, 7, 8));

        patient = new Patient();
        patient.setPatientId(1L);
        patient.setName("Milton");
        patient.setPhone("873307789");
        patient.setDataNascimento(LocalDate.of(2004, 7, 8));
        patient.setAccount(account);
    }

    @Test
    @DisplayName("Should create patient with successfully")
    void createPatient() throws Exception {

        when(patientService.registerPatient(any(PatientRequest.class))).thenReturn(patientResponse);

        mockMvc.perform(post("/patients/save")
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                        .content(objectMapper.writeValueAsString(patientRequest)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON_VALUE));

        verify(patientService, times(1)).registerPatient(any(PatientRequest.class));
    }

    @Test @DisplayName("Should Return all patient with page")
    void getAllPatient() throws Exception {

        PatientResponse patient = new PatientResponse();
        patient.setPatientId(1L);
        patient.setName("Milton");
        patient.setPhone("873307789");
        patient.setDataNascimento(LocalDate.of(2004, 7, 8));

        Pageable pageable = PageRequest.of(0,20);

        List<PatientResponse> patientList = List.of(patient);

        Page<PatientResponse> responses = new PageImpl<>(patientList , pageable, patientList.size());

        when(patientService.findAllPatient(pageable)).thenReturn(responses);

        mockMvc.perform(get("/patients/getAllPatient"))
                .andExpect(status().isOk());

        verify(patientService, times(1)).findAllPatient(pageable);
    }
        //DB_PASSWORD=Chambule;DB_USERNAME=postgres;JWT_SECRET=Chambule123456789

    @Test @DisplayName("Should find patient by id with id exists")
    void getOnePatient() throws Exception {

        when(patientService.findByIdPatient(1L, authentication)).thenReturn(patientResponse);

        mockMvc.perform(get("/patients/{id}",1L)
                .principal(authentication))
                .andExpect(status().isOk());

        verify(patientService, times(1)).findByIdPatient(1L, authentication);
    }

    @Test @DisplayName("Should delete patient when id exists and authenticated")
    void deleteOnePatient() throws Exception {

        mockMvc.perform(delete("/patients/{id}",1).principal(authentication))
                .andExpect(status().isNoContent());

        verify(patientService, times(1)).deleteById(1L, authentication);
    }

    @Test @DisplayName("Should update patient when id exist and authenticated")
    void updateOnePatient() throws Exception {

        when(patientService.updatePatient(eq(1L),any(PatientRequest.class),any())).thenReturn(patientResponse);

        mockMvc.perform(put("/patients/{id}",1L)
                .principal(authentication)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .content(objectMapper.writeValueAsString(patientRequest)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON_VALUE));

        verify(patientService, times(1)).updatePatient(eq(1L),any(PatientRequest.class),any());
    }
}