package br.com.josias.cliniccare.paciente;

import br.com.josias.cliniccare.core.exception.RegraDeNegocioException;
import br.com.josias.cliniccare.paciente.dto.PacienteCreateDTO;
import br.com.josias.cliniccare.paciente.dto.PacienteDTO;
import br.com.josias.cliniccare.paciente.dto.PacienteUpdateDTO;
import br.com.josias.cliniccare.usuario.Role;
import br.com.josias.cliniccare.usuario.Usuario;
import br.com.josias.cliniccare.usuario.UsuarioService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class PacienteServiceTest {

	@Mock
	private PacienteRepository pacienteRepository;

	@Mock
	private UsuarioService usuarioService;

	@InjectMocks
	private PacienteService pacienteService;

	@Nested
	class Buscar {

		@Test
		@DisplayName("Deve Buscar Pacientes Paginados")
		void deveBuscarPacientesPaginados() {

			Pageable pageable = PageRequest.of(0, 10);

			List<PacienteDTO> pacientes = List.of(
					new PacienteDTO(UUID.randomUUID(), "Jojo", "1152637627", LocalDate.of(2003, 9, 29)),
					new PacienteDTO(UUID.randomUUID(), "Jojo", "1152637627", LocalDate.of(2003, 9, 29)));

			Page<PacienteDTO> page = new PageImpl<>(pacientes);

			when(pacienteRepository.findAllDTO(pageable)).thenReturn(page);

			Page<PacienteDTO> resultado = pacienteService.findAllDTO(pageable);

			assertNotNull(resultado);
			assertEquals(2, resultado.getContent().size());

			verify(pacienteRepository).findAllDTO(pageable);
		}

		@Test
		@DisplayName("Deve Buscar Pacientes Pelo Id")
		void deveBuscarPacientesPeloId() {
			UUID id = UUID.randomUUID();

			PacienteDTO paciente = new PacienteDTO(id, "Jojo", "1152637627", LocalDate.of(2003, 9, 29));

			when(pacienteRepository.findByIdDTO(id)).thenReturn(Optional.of(paciente));

			PacienteDTO resultado = pacienteService.findByIdDTO(id);

			assertNotNull(resultado);
			verify(pacienteRepository).findByIdDTO(id);
		}

		@Test
		@DisplayName("Deve Retornar Erro Ao Buscar Pacientes Pelo Id")
		void deveRetornarErroAoBuscarPacientesPeloId() {
			when(pacienteRepository.findByIdDTO(any())).thenReturn(Optional.empty());

			assertThrows(RegraDeNegocioException.class, () -> pacienteService.findByIdDTO(UUID.randomUUID()));
		}

		@Test
		@DisplayName("Deve Retornar Pacientes Agrupados Por Faixa Etária")
		void deveRetornarPacientesAgrupadosPorFaixaEtaria() {
			List<PacienteDTO> pacientes = List.of(
					new PacienteDTO(UUID.randomUUID(), "João", "1152637627", LocalDate.of(2003, 9, 29)),
					new PacienteDTO(UUID.randomUUID(), "José", "1152637627", LocalDate.of(2020, 9, 29)));

			when(pacienteRepository.findAllPacienteDTO()).thenReturn(pacientes);

			Map<String, List<PacienteDTO>> stringListMap = pacienteService.agruparPorIdade();

			verify(pacienteRepository).findAllPacienteDTO();
			assertEquals(1, stringListMap.get("18 a 60").size());
			assertEquals(1, stringListMap.get("Menores de 18").size());

			assertEquals("João", stringListMap.get("18 a 60").get(0).nome());
		}

		@Test
		@DisplayName("Deve Retornar Faixa Etária Correta Pela Data De Nascimento Do Cliente")
		void deveRetornarFaixaEtariaCorretaPeloPaciente() {
			PacienteDTO pacienteDTO = new PacienteDTO(UUID.randomUUID(), "João", "1152637627",
					LocalDate.of(2003, 9, 29));

			assertEquals("18 a 60", pacienteService.faixaEtaria(pacienteDTO));
		}

	}

	@Nested
	class Salvar {

		@Test
		@DisplayName("Deve Salvar Um Novo Paciente E Retornar Um DTO Com Os Dados Cadastrados")
		void deveSalvarUmNovoPacienteERetornarUmDTO() {
			ArgumentCaptor<Paciente> captor = ArgumentCaptor.forClass(Paciente.class);

			Usuario usuario = new Usuario();

			usuario.setId(UUID.randomUUID());
			usuario.setEmail("josiasjt3@gmail.com");
			usuario.setSenha("123");
			usuario.setRole(Role.PACIENTE);

			when(usuarioService.cadastrar("josiasjt3@gmail.com", "123", Role.PACIENTE)).thenReturn(usuario);

			PacienteCreateDTO createDTO = new PacienteCreateDTO("josiasjt3@gmail.com", "123", "Josias", "221223",
					LocalDate.of(2020, 9, 29));

			PacienteDTO retorno = pacienteService.save(createDTO);
			verify(pacienteRepository).save(captor.capture());

			Paciente pacienteEnviado = captor.getValue();

			assertEquals("Josias", pacienteEnviado.getNome());
			assertEquals("221223", pacienteEnviado.getCpf());
			assertEquals(usuario, pacienteEnviado.getUsuario());
			verify(usuarioService).cadastrar("josiasjt3@gmail.com", "123", Role.PACIENTE);
			assertNotNull(retorno);
			assertEquals("Josias", retorno.nome());
		}
	}

	@Nested
	class Deletar {

		@Test
		void deveDeletarPacienteDoBancoDeDados() {
			UUID id = UUID.randomUUID();

			when(pacienteRepository.existsById(id)).thenReturn(true);

			pacienteService.deletar(id);

			verify(pacienteRepository).existsById(id);
			verify(pacienteRepository).deleteById(id);
		}

		@Test
		void deveRetornarErroAoNaoEncontrarPaciente() {
			UUID id = UUID.randomUUID();

			when(pacienteRepository.existsById(id)).thenReturn(false);

			assertThrows(RegraDeNegocioException.class, () -> pacienteService.deletar(id));
		}
	}

	@Nested
	class Editar {

		@Test
		void deveRetornarOUsuarioComSeusDadosEditados() {
			UUID id = UUID.randomUUID();

			Paciente paciente = new Paciente(id, "Josias", "221223",
					LocalDate.of(2020, 9, 29), null);

			when(pacienteRepository.findById(id)).thenReturn(Optional.of(paciente));

			PacienteUpdateDTO updateDTO = new PacienteUpdateDTO("Maria", "666666666", null);

			PacienteDTO resultado = pacienteService.editar(id, updateDTO);

			verify(pacienteRepository).findById(id);
			verify(pacienteRepository).save(paciente);
			assertEquals("Maria", resultado.nome());
			assertEquals(LocalDate.of(2020, 9, 29), resultado.dataNascimento());
			assertEquals("666666666", resultado.cpf());
		}

		@Test
		void deveRetornarErroAoNãoEncontrarPaciente() {
			when(pacienteRepository.findById(any())).thenReturn(Optional.empty());

			assertThrows(RegraDeNegocioException.class,
					() -> pacienteService.editar(UUID.randomUUID(), new PacienteUpdateDTO(null, null, null)));
		}
	}
}
