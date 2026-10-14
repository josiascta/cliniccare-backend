package br.com.josias.cliniccare.medico;

import br.com.josias.cliniccare.core.exception.RegraDeNegocioException;
import br.com.josias.cliniccare.medico.dto.MedicoCreateDTO;
import br.com.josias.cliniccare.medico.dto.MedicoDTO;
import br.com.josias.cliniccare.medico.dto.MedicoUpdateDTO;
import br.com.josias.cliniccare.usuario.Role;
import br.com.josias.cliniccare.usuario.Usuario;
import br.com.josias.cliniccare.usuario.UsuarioService;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MedicoServiceTest {

	@Mock
	private UsuarioService usuarioService;

	@Mock
	private MedicoRepository medicoRepository;

	@InjectMocks
	private MedicoService medicoService;

	@Nested
	class Buscar {

		@Test
		void deveBuscarMedicosPaginados() {
			UUID idUm = UUID.randomUUID();
			UUID idDois = UUID.randomUUID();

			Pageable pageable = PageRequest.of(0, 10);

			List<MedicoDTO> medicos = List.of(
					new MedicoDTO(idUm, "Dr. João Silva", "CRM-PB 12345", "Cardiologia", new BigDecimal("350.00")),
					new MedicoDTO(idDois, "Dra. Maria Santos", "CRM-PB 67890", "Dermatologia",
							new BigDecimal("280.00")));

			Page<MedicoDTO> page = new PageImpl<>(medicos);

			when(medicoRepository.findAllDTO(pageable)).thenReturn(page);

			Page<MedicoDTO> resultado = medicoService.findAllDTO(pageable);

			assertNotNull(resultado);
			assertEquals("Dr. João Silva", resultado.getContent().get(0).nome());
			assertEquals(idUm, resultado.getContent().get(0).id());

			verify(medicoRepository).findAllDTO(pageable);
		}

		@Test
		void deveRetornarUmMedicoPorId() {
			UUID id = UUID.randomUUID();

			MedicoDTO medico = new MedicoDTO(id, "Dr. João Silva", "CRM-PB 12345", "Cardiologia",
					new BigDecimal("350.00"));

			when(medicoRepository.findByIdDTO(id)).thenReturn(Optional.of(medico));

			MedicoDTO resultado = medicoService.findByIdDTO(id);

			assertNotNull(resultado);
			assertEquals(id, resultado.id());
			assertEquals(medico.nome(), resultado.nome());
			assertEquals(medico.valorConsulta(), resultado.valorConsulta());

			verify(medicoRepository).findByIdDTO(id);
		}

		@Test
		void deveRetornarUmErroAoBuscarUmMedicoComIDInexistente() {
			UUID id = UUID.randomUUID();

			when(medicoRepository.findByIdDTO(any(UUID.class))).thenReturn(Optional.empty());

			RegraDeNegocioException regraDeNegocioException = assertThrows(RegraDeNegocioException.class, () -> medicoService.findByIdDTO(id));
			verify(medicoRepository).findByIdDTO(id);
			assertEquals("Não existe médico com esse id: " + id, regraDeNegocioException.getMessage());
		}
	}

	@Nested
	class Salvar{

		@Test
		void deveSalvarUmNovoMedicoERetornarUmDTO() {
			UUID id = UUID.randomUUID();
			String email = "josiasjt3@gmail.com";
			String senha = "123";
			String senhaHasheada = "123hash";
			Role role = Role.MEDICO;

			Usuario usuario = new Usuario(id, email, senhaHasheada, role);

			MedicoCreateDTO createDTO = new MedicoCreateDTO(
					email,
					senha,
					"Josias Silva",
					"CRM-PB 12345",
					"Cardiologia",
					new BigDecimal("350.00")
			);

			when(usuarioService.cadastrar(createDTO.email(), createDTO.senha(), role)).thenReturn(usuario);

			ArgumentCaptor<Medico> captor = ArgumentCaptor.forClass(Medico.class);

			MedicoDTO retorno = medicoService.save(createDTO);

			verify(medicoRepository).save(captor.capture());

			Medico medicoCapturado = captor.getValue();

			assertNotNull(retorno);
			verify(usuarioService).cadastrar(createDTO.email(), createDTO.senha(), role);
			assertEquals(usuario, medicoCapturado.getUsuario());
			assertEquals(createDTO.nome(), medicoCapturado.getNome());
			assertEquals(createDTO.crm(), medicoCapturado.getCrm());
			assertEquals(createDTO.especialidade(), medicoCapturado.getEspecialidade());
			assertEquals(createDTO.valorConsulta(), medicoCapturado.getValorConsulta());
			assertEquals(createDTO.nome(), retorno.nome());

		}
	}

	@Nested
	class Editar{

		@Test
		void deveEditarUmMedicoERetornarEditado(){
			UUID id = UUID.randomUUID();

			Medico medico = new Medico(id, "Dr. João Silva", "CRM-PB 12345", "Cardiologia",
					new BigDecimal("350.00"), null);

			MedicoUpdateDTO medicoUpdateDTO = new MedicoUpdateDTO("Josias Carneiro", "CRM-SP 12345", "Psiquiatria",new BigDecimal("450.00") );

			when(medicoRepository.findByUsuarioId(id)).thenReturn(Optional.of(medico));

			MedicoDTO retorno = medicoService.editar(id, medicoUpdateDTO);

			assertEquals(medicoUpdateDTO.nome(), retorno.nome());
			assertEquals(medicoUpdateDTO.especialidade(), retorno.especialidade());
			assertEquals(medicoUpdateDTO.crm(), retorno.crm());
			assertEquals(medicoUpdateDTO.valorConsulta(), retorno.valorConsulta());
			verify(medicoRepository).save(medico);
			verify(medicoRepository).findByUsuarioId(id);
		}

		@Test
		void deveEditarUmMedicoPorPartes(){
			UUID id = UUID.randomUUID();

			Medico medico = new Medico(id, "Dr. João Silva", "CRM-PB 12345", "Cardiologia",
					new BigDecimal("350.00"), null);

			MedicoUpdateDTO medicoUpdateDTO = new MedicoUpdateDTO(null, "CRM-PE 12345", "Dermatologista",null );

			when(medicoRepository.findByUsuarioId(id)).thenReturn(Optional.of(medico));

			MedicoDTO retorno = medicoService.editar(id, medicoUpdateDTO);

			assertEquals(medico.getNome(), retorno.nome());
			assertEquals(medicoUpdateDTO.especialidade(), retorno.especialidade());
			assertEquals(medicoUpdateDTO.crm(), retorno.crm());
			assertEquals(medico.getValorConsulta(), retorno.valorConsulta());
			verify(medicoRepository).save(medico);
		}

		@Test
		void deveRetornarErroAoEditarUmMedicoInexistente(){
			UUID id = UUID.randomUUID();
			MedicoUpdateDTO medicoUpdateDTO = new MedicoUpdateDTO(null, "CRM-PE 12345", "Dermatologista",null );

			when(medicoRepository.findByUsuarioId(id)).thenReturn(Optional.empty());

			assertThrows(RegraDeNegocioException.class, () -> medicoService.editar(id, medicoUpdateDTO));
			verify(medicoRepository).findByUsuarioId(id);
			verify(medicoRepository, never()).save(any(Medico.class));
		}
	}

	@Nested
	class Deletar{

		@Test
		void deveDeletarUmMedicoExistente(){
			UUID id = UUID.randomUUID();

			when(medicoRepository.existsById(id)).thenReturn(true);

			medicoService.delete(id);

			verify(medicoRepository).existsById(id);
			verify(medicoRepository).deleteById(id);
		}

		@Test
		void deveLancarExcecaoAoDeletarMedicoInexistente(){
			UUID id = UUID.randomUUID();

			when(medicoRepository.existsById(id)).thenReturn(false);

			assertThrows(RegraDeNegocioException.class, () -> medicoService.delete(id));

			verify(medicoRepository).existsById(id);
			verify(medicoRepository, never()).deleteById(id);
		}
	}
}
