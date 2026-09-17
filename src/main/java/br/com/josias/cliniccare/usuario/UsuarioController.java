package br.com.josias.cliniccare.usuario;

import br.com.josias.cliniccare.usuario.dto.UsuarioCreateDTO;
import br.com.josias.cliniccare.usuario.dto.UsuarioDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UsuarioDTO> cadastrar(@RequestBody UsuarioCreateDTO usuarioCreateDTO){
        Usuario usuario = usuarioService.cadastrar(usuarioCreateDTO.email(), usuarioCreateDTO.senha(), usuarioCreateDTO.role());

        return ResponseEntity.status(HttpStatus.CREATED).body(new UsuarioDTO(usuario));
    }
}
