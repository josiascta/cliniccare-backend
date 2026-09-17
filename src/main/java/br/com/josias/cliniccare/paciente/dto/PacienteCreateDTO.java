package br.com.josias.cliniccare.paciente.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.br.CPF;
import java.time.LocalDate;

public record PacienteCreateDTO(@NotBlank @Email String email,
                                @NotBlank String senha,String nome, @CPF String cpf, LocalDate dataNascimento) {}
