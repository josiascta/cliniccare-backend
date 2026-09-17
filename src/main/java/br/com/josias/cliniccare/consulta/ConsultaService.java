package br.com.josias.cliniccare.consulta;

import br.com.josias.cliniccare.consulta.dto.ConsultaCreateDTO;
import br.com.josias.cliniccare.consulta.dto.ConsultaDTO;
import br.com.josias.cliniccare.consulta.dto.ConsultaResumoDTO;
import br.com.josias.cliniccare.core.exception.RegraDeNegocioException;
import br.com.josias.cliniccare.medico.Medico;
import br.com.josias.cliniccare.medico.MedicoRepository;
import br.com.josias.cliniccare.paciente.Paciente;
import br.com.josias.cliniccare.paciente.PacienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final PacienteRepository pacienteRepository;
    private final MedicoRepository medicoRepository;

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

        Consulta consulta = new Consulta(null, dto.horario(), StatusConsulta.AGENDADA, medico.getValorConsulta(), medico, paciente);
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
}
