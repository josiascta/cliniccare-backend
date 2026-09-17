package br.com.josias.cliniccare.paciente.dto;

import org.hibernate.validator.constraints.br.CPF;

import java.time.LocalDate;

public record PacienteUpdateDTO(String nome, @CPF String cpf, LocalDate dataNascimento) {}
