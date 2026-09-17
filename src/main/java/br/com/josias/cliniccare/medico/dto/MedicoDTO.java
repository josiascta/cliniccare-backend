package br.com.josias.cliniccare.medico.dto;

import br.com.josias.cliniccare.medico.Medico;

import java.math.BigDecimal;
import java.util.UUID;

public record MedicoDTO(UUID id,
                        String nome,
                        String crm,
                        String especialidade,
                        BigDecimal valorConsulta) {

    public MedicoDTO(Medico medico){
        this(medico.getId(),
                medico.getNome(),
                medico.getCrm(),
                medico.getEspecialidade(),
                medico.getValorConsulta());
    }
}
