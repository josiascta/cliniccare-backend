package br.com.josias.cliniccare.prontuario.dto;

import jakarta.validation.constraints.NotBlank;

public record ProntuarioCreateDTO(
        @NotBlank
        String diagnostico,
        @NotBlank
        String prescricao) {
}
