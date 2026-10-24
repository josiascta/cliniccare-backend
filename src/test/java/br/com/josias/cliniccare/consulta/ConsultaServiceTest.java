package br.com.josias.cliniccare.consulta;

import br.com.josias.cliniccare.consulta.Notificacao.NotificacaoStrategy;
import br.com.josias.cliniccare.consulta.Pagamento.PagamentoStrategy;
import br.com.josias.cliniccare.consulta.dto.ConsultaCreateDTO;
import br.com.josias.cliniccare.consulta.dto.ConsultaDTO;
import br.com.josias.cliniccare.consulta.dto.ConsultaResumoDTO;
import br.com.josias.cliniccare.consulta.enums.StatusConsulta;
import br.com.josias.cliniccare.consulta.enums.StatusPagamento;
import br.com.josias.cliniccare.core.exception.RegraDeNegocioException;
import br.com.josias.cliniccare.medico.Medico;
import br.com.josias.cliniccare.medico.MedicoRepository;
import br.com.josias.cliniccare.paciente.Paciente;
import br.com.josias.cliniccare.paciente.PacienteRepository;
import br.com.josias.cliniccare.prontuario.ProntuarioRepository;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.services.lambda.LambdaClient;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

//todo parei em getConsultaMaisCara
@ExtendWith(MockitoExtension.class)
public class ConsultaServiceTest {

	@InjectMocks
	private ConsultaService consultaService;
	@Mock
	private ProntuarioRepository prontuarioRepository;
	@Mock
	private ConsultaRepository consultaRepository;
	@Mock
	private PacienteRepository pacienteRepository;
	@Mock
	private MedicoRepository medicoRepository;
	@Mock
	private LambdaClient lambdaClient;
	@Mock
	private Map<String, PagamentoStrategy> pagamentos;
	@Mock
	private Map<String, NotificacaoStrategy> notificacoes;

	@Nested
	class Buscar {

		@Test
		void deveConverterConsultaEncontradaParaDTO() {
			UUID id = UUID.randomUUID();
			LocalDateTime date = LocalDateTime.of(2026, 10, 14, 14, 30);
			BigDecimal valor = new BigDecimal("150.00");

			Consulta consulta = new Consulta(
					id,
					date,
					StatusConsulta.AGENDADA,
					StatusPagamento.PENDENTE,
					valor,
					null, // medico
					null  // paciente
			);

			when(consultaRepository.findByIdMedicoPaciente(id)).thenReturn(Optional.of(consulta));

			ConsultaDTO resultado = consultaService.findByIdMedicoPaciente(id);

			assertNotNull(resultado);
			assertEquals(id, resultado.id());
			assertEquals(StatusConsulta.AGENDADA, resultado.status());
			assertEquals(date, resultado.dataHora());
			assertEquals(valor, resultado.valorCobrado());

			assertNull(resultado.medico());
			assertNull(resultado.paciente());

			verify(consultaRepository).findByIdMedicoPaciente(id);
		}

		@Test
		void deveDarErroAoBuscarConsultaPorIdJuntoComMedicoEPaciente() {
			UUID id = UUID.randomUUID();

			when(consultaRepository.findByIdMedicoPaciente(id)).thenReturn(Optional.empty());

			RegraDeNegocioException excecao = assertThrows(RegraDeNegocioException.class,
					() -> consultaService.findByIdMedicoPaciente(id));

			assertEquals("Não existe consulta com o id: " + id, excecao.getMessage());

			verify(consultaRepository).findByIdMedicoPaciente(id);
		}

		@Test
		void deveBuscarTodasAsConsultasPorMedicoIdTransformadoEmDTO(){
			UUID id = UUID.randomUUID();
			List<UUID> pacientesId = List.of(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
			List<UUID> consultasId = List.of(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
			LocalDateTime futuro1 = LocalDateTime.now().plusDays(1);
			LocalDateTime futuro2 = LocalDateTime.now().plusDays(2);
			LocalDateTime passado = LocalDateTime.now().minusDays(1);

			List<Consulta> consultas = List.of(
					new Consulta(
							consultasId.get(0),
							futuro1,
							StatusConsulta.AGENDADA,
							StatusPagamento.PENDENTE,
							new BigDecimal("350.00"),
							null,
							new Paciente(
									pacientesId.get(0),
									"Ana Souza",
									"111111",
									LocalDate.of(1998, 4, 10),
									null
							)
					),
					new Consulta(
							consultasId.get(1),
							futuro2,
							StatusConsulta.AGENDADA,
							StatusPagamento.PENDENTE,
							new BigDecimal("350.00"),
							null,
							new Paciente(
									pacientesId.get(1),
									"Bruno Lima",
									"222222",
									LocalDate.of(1995, 7, 15),
									null
							)
					),
					new Consulta(
							consultasId.get(2),
							passado,
							StatusConsulta.AGENDADA,
							StatusPagamento.PENDENTE,
							new BigDecimal("350.00"),
							null,
							new Paciente(
									pacientesId.get(2),
									"Carla Mendes",
									"333333",
									LocalDate.of(2000, 2, 22),
									null
							)
					),
					new Consulta(
							consultasId.get(3),
							futuro1,
							StatusConsulta.REALIZADA,
							StatusPagamento.REALIZADO,
							new BigDecimal("350.00"),
							null,
							new Paciente(
									pacientesId.get(3),
									"Daniel Costa",
									"444444",
									LocalDate.of(1992, 11, 5),
									null
							)
					)
			);

			when(consultaRepository.findAllByMedicoId(id)).thenReturn(consultas);

			List<ConsultaResumoDTO> resultado = consultaService.findAllAgendadasByMedicoId(id);

			assertNotNull(resultado);
			assertEquals(2, resultado.size());
			assertEquals(consultasId.get(0), resultado.get(0).id());
			assertEquals(pacientesId.get(0), resultado.get(0).paciente_id());
			assertEquals(consultas.get(0).getDataHora(), resultado.get(0).dataHora());
			assertEquals(consultas.get(0).getStatus(), resultado.get(0).status());
			assertEquals(consultas.get(0).getValorCobrado(), resultado.get(0).valorCobrado());
			assertEquals(id, resultado.get(0).medico_id());

			assertEquals(consultasId.get(1), resultado.get(1).id());
			assertEquals(pacientesId.get(1), resultado.get(1).paciente_id());
			assertEquals(consultas.get(1).getDataHora(), resultado.get(1).dataHora());
			assertEquals(consultas.get(1).getStatus(), resultado.get(1).status());
			assertEquals(consultas.get(1).getValorCobrado(), resultado.get(1).valorCobrado());
			assertEquals(id, resultado.get(1).medico_id());

			verify(consultaRepository).findAllByMedicoId(id);
		}

		@Test
		void deveRetornarOFaturamentoDoMesAtualPorMedicoId(){
			UUID medicoId = UUID.randomUUID();

			LocalDateTime agora = LocalDateTime.now();
			LocalDateTime inicioMes = agora.withDayOfMonth(1).with(LocalTime.MIN);
			LocalDateTime inicioProximoMes = inicioMes.plusMonths(1);

			List<Consulta> consultas = List.of(
					new Consulta(
							UUID.randomUUID(),
							agora.withDayOfMonth(5).withHour(9).withMinute(0).withSecond(0).withNano(0),
							StatusConsulta.REALIZADA,
							StatusPagamento.REALIZADO,
							new BigDecimal("350.00"),
							null,
							null
					),
					new Consulta(
							UUID.randomUUID(),
							agora.withDayOfMonth(10).withHour(10).withMinute(30).withSecond(0).withNano(0),
							StatusConsulta.REALIZADA,
							StatusPagamento.REALIZADO,
							new BigDecimal("200.00"),
							null,
							null
					),
					new Consulta(
							UUID.randomUUID(),
							agora.withDayOfMonth(15).withHour(14).withMinute(0).withSecond(0).withNano(0),
							StatusConsulta.REALIZADA,
							StatusPagamento.REALIZADO,
							new BigDecimal("150.00"),
							null,
							null
					),
					new Consulta(
							UUID.randomUUID(),
							agora.withDayOfMonth(18).withHour(15).withMinute(0).withSecond(0).withNano(0),
							StatusConsulta.REALIZADA,
							StatusPagamento.REALIZADO,
							null,
							null,
							null
					)
			);

			when(consultaRepository
					.findAllRealizadasByMedicoId(medicoId, inicioMes, inicioProximoMes, StatusConsulta.REALIZADA))
					.thenReturn(consultas);

			BigDecimal totalResultado = consultaService.faturamentoMesAtual(medicoId);

			assertEquals(new BigDecimal("700.00"), totalResultado);
		}

		@Test
		void deveRetornarAConsultaMaisCara(){

		}
	}

	@Nested
	class Salvar {

		@Test
		void deveCriarUmaConsultaComSucessoERetornarDTO() {
			UUID medicoId = UUID.randomUUID();
			UUID pacienteId = UUID.randomUUID();
			LocalDateTime horario = LocalDateTime.of(2026, 10, 20, 14, 30);

			Medico medico = new Medico(medicoId, "Dr. João Silva", "CRM-PB 12345", "Cardiologia",
					new BigDecimal("350.00"), null);

			Paciente paciente = new Paciente(pacienteId, "Josias", "221223",
					LocalDate.of(2020, 9, 29), null);

			ConsultaCreateDTO consultaCreateDTO = new ConsultaCreateDTO(medicoId, pacienteId, horario);

			when(medicoRepository.findById(medicoId)).thenReturn(Optional.of(medico));

			when(consultaRepository.existsByMedicoIdAndDataHora(consultaCreateDTO.medicoId(),
					consultaCreateDTO.horario())).thenReturn(false);

			when(pacienteRepository.findById(pacienteId)).thenReturn(Optional.of(paciente));

			ArgumentCaptor<Consulta> captor = ArgumentCaptor.forClass(Consulta.class);

			ConsultaDTO consultaDTO = consultaService.save(consultaCreateDTO);

			verify(consultaRepository).save(captor.capture());

			Consulta consulta = captor.getValue();

			assertNotNull(consultaDTO);
			assertEquals(medicoId, consulta.getMedico().getId());
			assertEquals(pacienteId, consulta.getPaciente().getId());
			assertEquals(horario, consulta.getDataHora());
			assertEquals(StatusConsulta.AGENDADA, consulta.getStatus());
			assertEquals(StatusPagamento.PENDENTE, consulta.getStatusPagamento());
			assertEquals(medico.getValorConsulta(), consulta.getValorCobrado());
		}

		@Test
		void deveRetornarErroAposNaoEncontrarMedico() {
			UUID medicoId = UUID.randomUUID();
			when(medicoRepository.findById(medicoId)).thenReturn(Optional.empty());

			ConsultaCreateDTO consultaCreateDTO = new ConsultaCreateDTO(medicoId, null, null);

			RegraDeNegocioException regraDeNegocioException = assertThrows(RegraDeNegocioException.class,
					() -> consultaService.save(consultaCreateDTO));

			assertEquals("Não existe medico com o id: " + medicoId, regraDeNegocioException.getMessage());
			verify(medicoRepository).findById(medicoId);
			verifyNoInteractions(consultaRepository, pacienteRepository);
		}

		@Test
		void deveRetornarErroAposNaoEncontrarPaciente() {
			UUID medicoId = UUID.randomUUID();
			UUID pacienteId = UUID.randomUUID();
			LocalDateTime horario = LocalDateTime.of(2026, 10, 20, 14, 30);

			Medico medico = new Medico(medicoId, "Dr. João Silva", "CRM-PB 12345", "Cardiologia",
					new BigDecimal("350.00"), null);

			ConsultaCreateDTO consultaCreateDTO = new ConsultaCreateDTO(medicoId, pacienteId, horario);

			when(medicoRepository.findById(medicoId)).thenReturn(Optional.of(medico));

			when(consultaRepository.existsByMedicoIdAndDataHora(consultaCreateDTO.medicoId(),
					consultaCreateDTO.horario())).thenReturn(false);

			when(pacienteRepository.findById(pacienteId)).thenReturn(Optional.empty());

			RegraDeNegocioException regraDeNegocioException = assertThrows(RegraDeNegocioException.class,
					() -> consultaService.save(consultaCreateDTO));

			assertEquals("Não existe paciente com o id: " + pacienteId, regraDeNegocioException.getMessage());
			verify(pacienteRepository).findById(pacienteId);
			verify(consultaRepository, never()).save(any(Consulta.class));
		}

		@Test
		void deveLancarExcecaoQuandoHorarioEstiverIndisponivel() {
			UUID medicoId = UUID.randomUUID();
			LocalDateTime horario = LocalDateTime.of(2026, 10, 20, 14, 30);
			Medico medico = new Medico(medicoId, "Dr. João Silva", "CRM-PB 12345", "Cardiologia",
					new BigDecimal("350.00"), null);

			when(medicoRepository.findById(medicoId)).thenReturn(Optional.of(medico));

			when(consultaRepository.existsByMedicoIdAndDataHora(medicoId,
					horario)).thenReturn(true);

			ConsultaCreateDTO consultaCreateDTO = new ConsultaCreateDTO(medicoId, null, horario);

			RegraDeNegocioException regraDeNegocioException = assertThrows(RegraDeNegocioException.class,
					() -> consultaService.save(consultaCreateDTO));

			assertEquals("Horário não disponível para o médico: " + medico.getNome(),
					regraDeNegocioException.getMessage());
		}

	}
}
