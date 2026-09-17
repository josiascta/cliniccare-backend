package br.com.josias.cliniccare.usuario.dto;

import br.com.josias.cliniccare.usuario.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UsuarioCreateDTO (@NotBlank @Email String email,
                                @NotBlank String senha,
                                @NotNull Role role){
}
