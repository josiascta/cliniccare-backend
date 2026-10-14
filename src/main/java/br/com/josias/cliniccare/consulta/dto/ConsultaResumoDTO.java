package br.com.josias.cliniccare.consulta.dto;

import br.com.josias.cliniccare.consulta.enums.StatusConsulta;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record ConsultaResumoDTO (UUID id,
                                  LocalDateTime dataHora,
                                  StatusConsulta status,
                                  BigDecimal valorCobrado,
                                  UUID paciente_id,
                                  UUID medico_id){
}
