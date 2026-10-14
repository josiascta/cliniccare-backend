package br.com.josias.cliniccare.consulta;

import br.com.josias.cliniccare.consulta.dto.ConsultaDTO;
import br.com.josias.cliniccare.consulta.enums.StatusConsulta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConsultaRepository extends JpaRepository<Consulta, UUID> {

    @Query("SELECT c FROM Consulta c JOIN FETCH c.paciente JOIN FETCH c.medico " +
    "WHERE c.id = :id")
    Optional<Consulta> findByIdMedicoPaciente(@Param("id") UUID id);

    @Query("SELECT new br.com.josias.cliniccare.consulta.dto.ConsultaDTO(c.id, c.dataHora, c.status, c.valorCobrado) " +
            "from Consulta c " +
            "where c.paciente.id = :id")
    List<ConsultaDTO> findByPacienteId(@Param("id") UUID id);

    boolean existsByMedicoIdAndDataHora(UUID id, LocalDateTime dateTime);

    @Query("select c " +
            "from Consulta c " +
            "join fetch c.paciente p " +
            "where c.medico.id = :medicoId")
    List<Consulta> findAllByMedicoId(@Param("medicoId") UUID medicoId);

    @Query("select c " +
            "from Consulta c " +
            "where c.medico.id = :medicoId and " +
            "c.status = :status and " +
            "c.dataHora >= :inicioDoMes and " +
            "c.dataHora < :inicioDoProximoMes ")
    List<Consulta> findAllRealizadasByMedicoId(@Param("medicoId") UUID medicoId,
                                               @Param("inicioDoMes") LocalDateTime inicioDoMes,
                                               @Param("inicioDoProximoMes") LocalDateTime inicioDoProximoMes,
                                               @Param("status") StatusConsulta status);
}
