package br.com.josias.cliniccare.core.exception;

import java.time.LocalDateTime;

public record ErroDTO(Integer status, String message, LocalDateTime dataHora) {
}
