package br.com.josias.cliniccare.usuario;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UsuarioServiceTest {

	@InjectMocks
	private UsuarioService usuarioService;

	@Mock
	private UsuarioRepository usuarioRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Nested
	class Criar{

		@Test
		void deveCriarUmNovoUsuarioComOsDadosCorretos(){
			String email = "josiasjt3@gmail.com";
			String senha = "123";
			String senhaHasheada = "123hash";
			Role role = Role.PACIENTE;

			when(usuarioRepository.existsByEmail(email)).thenReturn(false);
			when(passwordEncoder.encode(senha)).thenReturn(senhaHasheada);

			usuarioService.cadastrar(email, senha, role);

			ArgumentCaptor<Usuario> captor = ArgumentCaptor.forClass(Usuario.class);

			verify(usuarioRepository).save(captor.capture());

			Usuario usuarioModificado = captor.getValue();

			assertEquals(role, usuarioModificado.getRole());
			assertEquals(senhaHasheada, usuarioModificado.getPassword());
			assertEquals("josiasjt3@gmail.com", usuarioModificado.getEmail());
			verify(passwordEncoder).encode(senha);
		}

	}
}
