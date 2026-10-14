package br.com.josias.cliniccare.medico;

import br.com.josias.cliniccare.consulta.enums.StatusConsulta;
import br.com.josias.cliniccare.medico.dto.MedicoDTO;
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
public interface MedicoRepository extends JpaRepository<Medico, UUID> {

    @Query("SELECT new br.com.josias.cliniccare.medico.dto.MedicoDTO(m.id, m.nome, m.crm, m.especialidade, m.valorConsulta) from Medico m " +
            "WHERE m.id = :id")
    Optional<MedicoDTO> findByIdDTO(@Param("id") UUID id);

    @Query("SELECT new br.com.josias.cliniccare.medico.dto.MedicoDTO(m.id, m.nome, m.crm, m.especialidade, m.valorConsulta) from Medico m")
    Page<MedicoDTO> findAllDTO(Pageable pageable);

    @Query(
            "SELECT new br.com.josias.cliniccare.medico.dto.MedicoDTO(m.id, m.nome, m.crm, m.especialidade, m.valorConsulta) " +
                    "from Consulta c join c.medico m " +
                    "WHERE c.status = :status " +
                    "GROUP BY m.id having count(c.id) > :quantidade"
    )
    List<MedicoDTO> findByQuantidadeConsultas(
            @Param("quantidade") Integer quantidade,
            @Param("status") StatusConsulta status
    );

    Optional<Medico> findByUsuarioId(UUID usuarioId); 
}
