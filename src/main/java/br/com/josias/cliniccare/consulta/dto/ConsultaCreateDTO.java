package br.com.josias.cliniccare.consulta.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record ConsultaCreateDTO(@NotNull
                                UUID medicoId,
                                @NotNull
                                UUID pacienteId,
                                @NotNull
                                @Future
                                LocalDateTime horario) {
}
