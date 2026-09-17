package br.com.josias.cliniccare.documento;

import br.com.josias.cliniccare.documento.dtos.DocumentoDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DocumentoRepository extends JpaRepository<Documento, Long> {

    @Query("SELECT new br.com.josias.cliniccare.documento.dtos.DocumentoDTO(d.id, d.nomeOriginal, d.urlS3, d.dataUpload) from " +
            "Documento d where d.paciente.id = :pacienteId")
    List<DocumentoDTO> findAllByPacienteId(@Param("pacienteId") UUID pacienteId);
}
