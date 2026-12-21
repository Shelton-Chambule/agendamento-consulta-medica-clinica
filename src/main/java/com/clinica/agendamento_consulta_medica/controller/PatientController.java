package com.clinica.agendamento_consulta_medica.controller;
import com.clinica.agendamento_consulta_medica.dto.request.PatientRequest;
import com.clinica.agendamento_consulta_medica.dto.response.PatientResponse;
import com.clinica.agendamento_consulta_medica.service.PatientService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/patients")
public class PatientController {

    private  final  PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @PostMapping("/save")
    public ResponseEntity<PatientResponse> createPatient(@Valid  @RequestBody PatientRequest patientRequestDTO) {
        log.info("Receiving request to create patient: {}", patientRequestDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body( patientService.registerPatient(patientRequestDTO));
    }

    @GetMapping("/getAllPatient")
    public ResponseEntity<Page<PatientResponse>> getAllPatient(Pageable pageable) {
        log.info("Receiving request to list all patients");
        return ResponseEntity.ok().body(patientService.findAllPatient(pageable));
    }

    @GetMapping("/{patientId}")
    public ResponseEntity<PatientResponse> getOnePatient(@PathVariable Long patientId, Authentication authentication) {
        log.info("Receiving request to fetch patient with id: {}", patientId);
        return ResponseEntity.status(HttpStatus.OK).body(patientService.findByIdPatient(patientId,authentication));
    }

    @DeleteMapping("/{patientId}")
    public ResponseEntity<Void> deleteOnePatient(@PathVariable Long patientId, Authentication authentication) {
        log.info("Receiving request to delete patient with id: {}", patientId);
        patientService.deleteById(patientId,authentication);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{patientId}")
    public ResponseEntity<PatientResponse> updateOnePatient(@PathVariable Long patientId, @Valid @RequestBody PatientRequest patient,Authentication authentication) {
        log.info("Receiving request to update patient with id: {}", patientId);
        return ResponseEntity.status(HttpStatus.OK).body(patientService.updatePatient(patientId, patient,authentication));
    }
}