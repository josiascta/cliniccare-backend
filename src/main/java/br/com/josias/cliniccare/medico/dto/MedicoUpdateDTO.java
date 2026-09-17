package br.com.josias.cliniccare.medico.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record MedicoUpdateDTO(
        String nome,
        @Size(min = 4, max = 10, message = "O CRM deve ter entre 4 e 10 caracteres")
        String crm,
        String especialidade,
        BigDecimal valorConsulta){}
