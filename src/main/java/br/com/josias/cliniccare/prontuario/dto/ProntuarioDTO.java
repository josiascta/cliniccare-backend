package br.com.josias.cliniccare.prontuario.dto;

import br.com.josias.cliniccare.consulta.dto.ConsultaDTO;
import br.com.josias.cliniccare.prontuario.Prontuario;

import java.util.UUID;

public record ProntuarioDTO(UUID id,
                            String diagnostico,
                            String prescricao,
                            ConsultaDTO consultaDTO) {

    public ProntuarioDTO(Prontuario prontuario){
        this(prontuario.getId(),
                prontuario.getDiagnostico(),
                prontuario.getPrescricao(),
                prontuario.getConsulta() != null ? new ConsultaDTO(prontuario.getConsulta()) : null);
    }
}
