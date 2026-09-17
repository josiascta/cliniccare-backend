package br.com.josias.cliniccare.medico.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record MedicoCreateDTO(@NotBlank @Email String email,
                              @NotBlank String senha,
                              @NotBlank
                              String nome,
                              @NotBlank
                              @Size(min = 4, max = 10, message = "O CRM deve ter entre 4 e 10 caracteres")
                              String crm,
                              @NotBlank
                              String especialidade,
                              @NotNull
                              BigDecimal valorConsulta){}

