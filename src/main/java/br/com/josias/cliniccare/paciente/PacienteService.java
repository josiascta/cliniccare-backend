package br.com.josias.cliniccare.paciente;

import br.com.josias.cliniccare.core.exception.RegraDeNegocioException;
import br.com.josias.cliniccare.paciente.dto.PacienteCreateDTO;
import br.com.josias.cliniccare.paciente.dto.PacienteDTO;
import br.com.josias.cliniccare.paciente.dto.PacienteUpdateDTO;
import br.com.josias.cliniccare.usuario.Role;
import br.com.josias.cliniccare.usuario.Usuario;
import br.com.josias.cliniccare.usuario.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PacienteService {

    private final PacienteRepository pacienteRepository;
    private final UsuarioService usuarioService;

    public Page<PacienteDTO> findAllDTO(Pageable pageable){
        return pacienteRepository.findAllDTO(pageable);
    }

    public PacienteDTO findByIdDTO(UUID id){
        return pacienteRepository.findByIdDTO(id)
                .orElseThrow(() -> new RegraDeNegocioException("Não existe paciente com esse id: " + id));
    }

    public PacienteDTO save(PacienteCreateDTO dto){
        Usuario usuario = usuarioService.cadastrar(dto.email(), dto.senha(), Role.PACIENTE);

        Paciente paciente = new Paciente();

        paciente.setNome(dto.nome());
        paciente.setCpf(dto.cpf());
        paciente.setDataNascimento(dto.dataNascimento());
        paciente.setUsuario(usuario);

        pacienteRepository.save(paciente);

        return new PacienteDTO(paciente);
    }

    public void deletar(UUID id){
        if(!pacienteRepository.existsById(id)){
            throw new RegraDeNegocioException("Não existe paciente com esse id: " + id);
        }

        pacienteRepository.deleteById(id);
    }

    public PacienteDTO editar(UUID id, PacienteUpdateDTO dto){
        Paciente paciente = pacienteRepository.findById(id)
                .orElseThrow(() -> new RegraDeNegocioException("Não existe paciente com esse id: " + id));


        if(dto.nome() != null && !dto.nome().isBlank()){
            paciente.setNome(dto.nome());
        }

        if(dto.cpf() != null && !dto.cpf().isBlank()){
            paciente.setCpf(dto.cpf());
        }

        if(dto.dataNascimento() != null){
            paciente.setDataNascimento(dto.dataNascimento());
        }

        pacienteRepository.save(paciente);
        return new PacienteDTO(paciente);
    }

    public Map<String, List<PacienteDTO>> agruparPorIdade(){
        return pacienteRepository
                .findAllPacienteDTO()
                .stream()
                .collect(Collectors.groupingBy(this::faixaEtaria));
    }

    private String faixaEtaria(PacienteDTO paciente){
        LocalDate dataNascimento = paciente.dataNascimento();
        LocalDate dataHoje = LocalDate.now();

        int idade = Period.between(dataNascimento, dataHoje).getYears();

        if(idade > 60){
            return "Acima de 60";
        } else if (idade >= 18) {
            return "18 a 60";
        }
        return "Menores de 18";
    }
}
