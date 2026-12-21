package com.clinica.agendamento_consulta_medica.controller;
import com.clinica.agendamento_consulta_medica.dto.request.ConsultationRequest;
import com.clinica.agendamento_consulta_medica.dto.response.ConsultationResponse;
import com.clinica.agendamento_consulta_medica.service.ConsultationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping( "/consultations")
@RequiredArgsConstructor
public class ConsultationController {

    private  final  ConsultationService consultationService;

    @PostMapping(value = "/save", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ConsultationResponse>  createConsultation(@Valid @RequestBody ConsultationRequest consultation){
        log.info("Receiving request to create consultation: {}", consultation);
        return ResponseEntity.status(HttpStatus.CREATED).body(consultationService.createConsultation(consultation));
    }

    @GetMapping("/getAll")
    public ResponseEntity<Page<ConsultationResponse>> getAllConsultation(Pageable pageable){
        log.info("Receiving request to list all consultations");
        return ResponseEntity.ok().body(consultationService.findAllConsultation(pageable));
    }

    @GetMapping("/{consultationId}")
    public ResponseEntity<ConsultationResponse> getOneConsultation(@PathVariable Long consultationId,
                                                                   Authentication authentication){
        log.info("Receiving request to fetch consultation with id: {}", consultationId);
        return ResponseEntity.ok().body(consultationService.findByIdConsultation(consultationId, authentication));
    }

    @DeleteMapping("/{consultationId}")
    public ResponseEntity<Void> deleteOneConsultation(@PathVariable Long consultationId, Authentication authentication){
        log.info("Receiving request to delete consultation with id: {}", consultationId);
        consultationService.deleteConsultationById(consultationId, authentication);
        return ResponseEntity.noContent().build();
    }

    @PutMapping(value = "/{consultationId}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ConsultationResponse> updateConsultation(@PathVariable Long consultationId,
                                                                   @Valid @RequestBody ConsultationRequest consultation,
                                                                   Authentication authentication){
        log.info("Receiving request to update consultation with id: {}", consultationId);
        return ResponseEntity.ok().body(consultationService.updateConsultation(consultationId, consultation, authentication));
    }
}