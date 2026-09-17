package br.com.josias.cliniccare.paciente.dto;

import br.com.josias.cliniccare.paciente.Paciente;

import java.time.LocalDate;
import java.util.UUID;

public record PacienteDTO(UUID id, String nome, String cpf, LocalDate dataNascimento) {

    public PacienteDTO(Paciente paciente) {
        this(paciente.getId(), paciente.getNome(), paciente.getCpf(), paciente.getDataNascimento());
    }
}
