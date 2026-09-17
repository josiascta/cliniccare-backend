package br.com.josias.cliniccare.paciente;

import br.com.josias.cliniccare.paciente.dto.PacienteDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PacienteRepository extends JpaRepository<Paciente, UUID> {

    @Query("SELECT new br.com.josias.cliniccare.paciente.dto.PacienteDTO(p.id, p.nome, p.cpf, p.dataNascimento) FROM Paciente p "
    + "WHERE p.id = :id")
    Optional<PacienteDTO> findByIdDTO(@Param("id") UUID id);

    @Query("SELECT new br.com.josias.cliniccare.paciente.dto.PacienteDTO(p.id, p.nome, p.cpf, p.dataNascimento) FROM Paciente p")
    Page<PacienteDTO> findAllDTO(Pageable pageable);

    @Query("SELECT new br.com.josias.cliniccare.paciente.dto.PacienteDTO(p.id, p.nome, p.cpf, p.dataNascimento) FROM Paciente p")
    List<PacienteDTO> findAllPacienteDTO();

    Optional<Paciente> findByUsuarioId(UUID usuarioId);
}
