package com.clinica.agendamento_consulta_medica.service;
import com.clinica.agendamento_consulta_medica.dto.request.PatientRequest;
import com.clinica.agendamento_consulta_medica.dto.response.PatientResponse;
import com.clinica.agendamento_consulta_medica.entity.Account;
import com.clinica.agendamento_consulta_medica.entity.Patient;
import com.clinica.agendamento_consulta_medica.entity.enums.AccountRole;
import com.clinica.agendamento_consulta_medica.exception.ResourceNotFoundException;
import com.clinica.agendamento_consulta_medica.mapper.PatientMapper;
import com.clinica.agendamento_consulta_medica.repository.AccountRepository;
import com.clinica.agendamento_consulta_medica.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private PatientService patientService;

    @Mock
    private PatientMapper patientMapper;

    @Mock
    private Authentication authentication;

    private Patient patient;

    private Patient patientSaved;

    private PatientRequest patientRequest;

    private Account account;

    private PatientResponse patientResponse;

    @BeforeEach
    void setUp() {

        account = new Account(1L, "shelton@gmail.com", "12345", AccountRole.PATIENT);

        patientRequest = new PatientRequest("Shelton", "shelton@gmail.com", "12345678", "873307789", LocalDate.of(2004, 8, 8));

        patientResponse = new PatientResponse(1L, "Shelton", "873307789", LocalDate.of(2004, 7, 8));

        patient = new Patient();
        patient.setPatientId(1L);
        patient.setName("Milton");
        patient.setPhone("873307789");
        patient.setDataNascimento(LocalDate.of(2004, 7, 8));
        patient.setAccount(account);

        patientSaved = new Patient();
        patientSaved.setPatientId(1L);
        patientSaved.setName("Shelton");
        patientSaved.setPhone("873307789");
        patientSaved.setDataNascimento(LocalDate.of(2004, 7, 8));
        patientSaved.setAccount(account);

    }

    @Test
    void shouldRegisterPatient() {

        when(accountRepository.existsByLogin(patientRequest.getLogin())).thenReturn(false);
        when(passwordEncoder.encode(patientRequest.getPassword())).thenReturn("encode-password");
        when(patientMapper.toEntity(patientRequest)).thenReturn(patient);
        when(patientRepository.save(patient)).thenReturn(patientSaved);
        when(patientMapper.toResponse(patientSaved)).thenReturn(patientResponse);

        PatientResponse response = patientService.registerPatient(patientRequest);

        assertEquals(1L, response.getPatientId());
        assertNotNull(response);

        verify(patientRepository, times(1)).save(patient);
    }

    @Test
    void shouldReturnAllPatientWithPage() {

        Pageable pageable = PageRequest.of(0, 20);

        List<Patient> patientResponseList = List.of(patientSaved);

        Page<Patient> patientPage = new PageImpl<>(patientResponseList, pageable, patientResponseList.size());

        when(patientRepository.findAll(pageable)).thenReturn(patientPage);
        when(patientMapper.toResponse(patientSaved)).thenReturn(patientResponse);

        Page<PatientResponse> responses = patientService.findAllPatient(pageable);

        assertEquals(1L, responses.getTotalElements());
        assertEquals(1L, responses.getNumberOfElements());

        verify(patientRepository, times(1)).findAll(pageable);
    }

    @Test
    void shouldFindByIdPatientWithIdExists() {

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(authentication.getName()).thenReturn("shelton@gmail.com");
        when(patientMapper.toResponse(patient)).thenReturn(patientResponse);

        PatientResponse patientResponse = patientService.findByIdPatient(1L, authentication);

        assertEquals(1L, patientResponse.getPatientId());
        assertNotNull(patientResponse);

        verify(patientRepository, times(1)).findById(1L);

    }

    @Test
    void findById_notShouldReturnPatientWithNotExists(){

        long idNotExist = 4L;

        when(patientRepository.findById(idNotExist)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> patientService.findByIdPatient(idNotExist,authentication));

    }

    @Test
    void update_shouldUpdatePatientWhenIdExists(){

        Patient patientUpdate = new Patient();
        patientUpdate.setPatientId(1L);
        patientUpdate.setName("Shelton");
        patientUpdate.setPhone("873307789");
        patientUpdate.setDataNascimento(LocalDate.of(2004, 7, 8));
        patientUpdate.setAccount(account);

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(authentication.getName()).thenReturn("shelton@gmail.com");
        when(patientRepository.save(any(Patient.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(patientMapper.toResponse(patientSaved)).thenReturn(patientResponse);

        PatientResponse response = patientService.updatePatient(1L,patientRequest,authentication);

        assertEquals(1L,response.getPatientId());
        assertEquals("Shelton", response.getName());
        assertNotNull(response);

        verify(patientRepository, times(1)).save(patientSaved);

    }

    @Test
    void update_notShouldUpdatePatientWithIdNotExist(){

        long idNotExist = 4L;

        when(patientRepository.findById(idNotExist)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,() -> patientService.updatePatient(4L, patientRequest, authentication));

        verify(patientRepository, times(0)).save(any());
    }

    @Test
    void delete_shouldDeletePatientByIdWhenIdPatientExists(){

        when(patientRepository.findById(1L)).thenReturn(Optional.of(patient));
        when(authentication.getName()).thenReturn("shelton@gmail.com");

        assertDoesNotThrow(() -> patientService.deleteById(1L,authentication));

        verify(patientRepository, times(1)).delete(patient);
    }

    @Test
    void delete_notShouldDeletePatientWhenPatientIdNotExist(){

        when(patientRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> patientService.deleteById(1L, authentication));

        verify(patientRepository, times(0)).delete(any());
    }


}