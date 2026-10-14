package br.com.josias.cliniccare.consulta.dto;

import br.com.josias.cliniccare.consulta.Consulta;
import br.com.josias.cliniccare.consulta.enums.StatusConsulta;
import br.com.josias.cliniccare.medico.dto.MedicoDTO;
import br.com.josias.cliniccare.paciente.dto.PacienteDTO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ConsultaDTO (UUID id,
                           LocalDateTime dataHora,
                           StatusConsulta status,
                           BigDecimal valorCobrado,
                           PacienteDTO paciente,
                           MedicoDTO medico){

    public ConsultaDTO(Consulta consulta){
        this(consulta.getId(),
                consulta.getDataHora(),
                consulta.getStatus(),
                consulta.getValorCobrado(),
                consulta.getPaciente() != null ? new PacienteDTO(consulta.getPaciente()) : null,
                consulta.getMedico() != null ? new MedicoDTO(consulta.getMedico()) : null);
    }

    public ConsultaDTO(UUID id,
                       LocalDateTime dataHora,
                       StatusConsulta status,
                       BigDecimal valorCobrado){
        this(id, dataHora, status, valorCobrado, null, null);
    }
}
