package br.com.josias.cliniccare.usuario;

import br.com.josias.cliniccare.core.exception.RegraDeNegocioException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Usuario cadastrar(String email, String senha, Role role){

        if(usuarioRepository.existsByEmail(email)){
            throw new RegraDeNegocioException("Já existe uma conta cadastrada com esse email");
        }

        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setRole(role);

        String senhaHasheada = passwordEncoder.encode(senha);
        usuario.setSenha(senhaHasheada);

        return usuarioRepository.save(usuario);
    }
}
