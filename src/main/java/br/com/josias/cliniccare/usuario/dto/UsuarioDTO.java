package br.com.josias.cliniccare.usuario.dto;

import br.com.josias.cliniccare.usuario.Role;
import br.com.josias.cliniccare.usuario.Usuario;

import java.util.UUID;

public record UsuarioDTO (UUID id,
                          String email,
                          Role role) {
    public UsuarioDTO(Usuario usuario){
        this(usuario.getId(), usuario.getEmail(), usuario.getRole());
    }
}
