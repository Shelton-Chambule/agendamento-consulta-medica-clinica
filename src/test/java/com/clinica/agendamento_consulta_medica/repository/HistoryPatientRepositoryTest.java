package com.clinica.agendamento_consulta_medica.repository;
import com.clinica.agendamento_consulta_medica.entity.*;
import com.clinica.agendamento_consulta_medica.entity.enums.StatusConsultation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.AutoConfigureDataJpa;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.ActiveProfiles;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase
@AutoConfigureDataJpa
@ActiveProfiles(profiles = "test")
class HistoryPatientRepositoryTest {

    @Autowired
    private HistoryPatientRepository historyPatientRepository;

    @Autowired
    private ConsultationRepository consultationRepository;

    private Consultation consultationSaved;

    @BeforeEach
    void setUp(){

       consultationRepository.save(consultationSaved = new Consultation(null,LocalDateTime.now(),LocalDate.of(2026, 12, 11),LocalTime.of(15, 30),Duration.ofMinutes(45),StatusConsultation.WAITING,"Dor de cabeca de uma patient!"));

    }
    @Test
    void shouldFindByIdConsultation(){

        HistoryPatient historyPatient = historyPatientRepository.save(new HistoryPatient(null, consultationSaved,StatusConsultation.WAITING));

        HistoryPatient history = historyPatientRepository.findByConsultation_Id(historyPatient.getId());

        assertEquals(1L, history.getId());
    }

}