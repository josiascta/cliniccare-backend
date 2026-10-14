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
import br.com.josias.cliniccare.prontuario.Prontuario;
import br.com.josias.cliniccare.prontuario.ProntuarioRepository;
import br.com.josias.cliniccare.prontuario.dto.ProntuarioCreateDTO;
import br.com.josias.cliniccare.prontuario.dto.ProntuarioDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.lambda.LambdaClient;
import software.amazon.awssdk.services.lambda.model.InvocationType;
import software.amazon.awssdk.services.lambda.model.InvokeRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ConsultaService {

    private final ProntuarioRepository prontuarioRepository;
    private final ConsultaRepository consultaRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;
    private final LambdaClient lambdaClient;
    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
    private final Map<String, PagamentoStrategy> pagamentos;
    private final Map<String, NotificacaoStrategy> notificacoes;

    public ConsultaDTO findByIdMedicoPaciente(UUID id){
        return consultaRepository.findByIdMedicoPaciente(id)
                .map(ConsultaDTO::new)
                .orElseThrow(() -> new RegraDeNegocioException("Não existe consulta com o id: " + id));
    }

    public ConsultaDTO save(ConsultaCreateDTO dto){
        Medico medico = medicoRepository.findById(dto.medicoId())
                .orElseThrow(() -> new RegraDeNegocioException("Não existe medico com o id: " + dto.medicoId()));

        if(consultaRepository.existsByMedicoIdAndDataHora(dto.medicoId(), dto.horario())){
            throw new RegraDeNegocioException("Horário não disponível para o médico: " + medico.getNome());
        }

        Paciente paciente = pacienteRepository.findById(dto.pacienteId())
                .orElseThrow(() -> new RegraDeNegocioException("Não existe paciente com o id: " + dto.pacienteId()));

        Consulta consulta = new Consulta(null, dto.horario(), StatusConsulta.AGENDADA, StatusPagamento.PENDENTE, medico.getValorConsulta(), medico, paciente);
        consultaRepository.save(consulta);

        return new ConsultaDTO(consulta);
    }

    public List<ConsultaResumoDTO> findAllAgendadasByMedicoId(UUID medicoId){
        return consultaRepository.findAllByMedicoId(medicoId)
                .stream().filter((c) -> c.getStatus() == StatusConsulta.AGENDADA &&
                        c.getDataHora().isAfter(LocalDateTime.now()))
                        .map((c) -> new ConsultaResumoDTO(c.getId(), c.getDataHora(), c.getStatus(), c.getValorCobrado(), c.getPaciente().getId(), medicoId))
                .toList();
    }

    public BigDecimal faturamentoMesAtual(UUID id){
        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime inicioMes = agora.withDayOfMonth(1).with(LocalTime.MIN);
        LocalDateTime inicioProximoMes = inicioMes.plusMonths(1);

        return consultaRepository
                .findAllRealizadasByMedicoId(id, inicioMes, inicioProximoMes,  StatusConsulta.REALIZADA)
                .stream()
                .filter((c) -> c.getValorCobrado() != null)
                .map(Consulta::getValorCobrado)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public ConsultaDTO getConsultaMaisCara(UUID id){
        return consultaRepository
                .findByPacienteId(id)
                .stream()
                .max(Comparator.comparing(ConsultaDTO::valorCobrado))
                .orElseThrow(() -> new RegraDeNegocioException("Nenhuma consulta para esse paciente"));
    }

    // LAMBDA

    private void notificarFaturamentoConsulta(ProntuarioDTO prontuarioDTO) {
        try {
            String jsonPayload = objectMapper.writeValueAsString(prontuarioDTO);

            InvokeRequest request = InvokeRequest.builder()
                    .functionName("ProcessarFaturamento")
                    .payload(SdkBytes.fromUtf8String(jsonPayload))
                    .invocationType(InvocationType.EVENT)
                    .build();

           lambdaClient.invoke(request);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao acionar a Lambda de faturamento", e);
        }
    }

    @Transactional
    public ProntuarioDTO finalizarConsulta(UUID idConsulta, ProntuarioCreateDTO dto){

        Consulta consulta = consultaRepository.findByIdMedicoPaciente(idConsulta)
                .orElseThrow(() -> new RegraDeNegocioException("consulta não existente"));

        if(consulta.getStatus() == StatusConsulta.CANCELADA){
            throw new RegraDeNegocioException("consulta cancelada");
        } else if (consulta.getStatus() == StatusConsulta.REALIZADA) {
            throw new RegraDeNegocioException("consulta já realizada");
        }

        consulta.setStatus(StatusConsulta.REALIZADA);

        Prontuario prontuario = new Prontuario();

        prontuario.setDiagnostico(dto.diagnostico());
        prontuario.setPrescricao(dto.prescricao());
        prontuario.setConsulta(consulta);

        prontuarioRepository.save(prontuario);
        consultaRepository.save(consulta);

        ProntuarioDTO prontuarioDTO = new ProntuarioDTO(prontuario);

        notificarFaturamentoConsulta(prontuarioDTO);

        return prontuarioDTO;
    }

    public void realizarPagamento(UUID idConsulta, String tipoDePagamento){
        Consulta consulta = consultaRepository.findById(idConsulta)
                .orElseThrow(() -> new RegraDeNegocioException("consulta não existente"));

        PagamentoStrategy pagamento = pagamentos.get(tipoDePagamento);

        if(pagamento == null){
            throw new RegraDeNegocioException("Tipo de pagamento não existente");
        }

        pagamento.realizarPagamento();

        consulta.setStatusPagamento(StatusPagamento.REALIZADO);
        consultaRepository.save(consulta);
    }

    public void enviarNotificacao(String metodo, String destinatario, String mensagem){
        NotificacaoStrategy notificacao = notificacoes.get(metodo);

        if(notificacao == null){
            throw new RegraDeNegocioException("metodo de notificação não existente");
        }

        notificacao.enviarNotificacao(destinatario, mensagem);
    }
}
