package br.com.josias.cliniccare.medico;

import br.com.josias.cliniccare.consulta.enums.StatusConsulta;
import br.com.josias.cliniccare.core.exception.RegraDeNegocioException;
import br.com.josias.cliniccare.medico.dto.MedicoCreateDTO;
import br.com.josias.cliniccare.medico.dto.MedicoDTO;
import br.com.josias.cliniccare.medico.dto.MedicoUpdateDTO;
import br.com.josias.cliniccare.usuario.Role;
import br.com.josias.cliniccare.usuario.Usuario;
import br.com.josias.cliniccare.usuario.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MedicoService {

    private final MedicoRepository medicoRepository;
    private final UsuarioService usuarioService;

    public Page<MedicoDTO> findAllDTO(Pageable pageable){
        return medicoRepository.findAllDTO(pageable);
    }

    public MedicoDTO findByIdDTO(UUID id){
        return medicoRepository.findByIdDTO(id).
                orElseThrow(() -> new RegraDeNegocioException("Não existe médico com esse id: " + id));
    }


    @Transactional
    public MedicoDTO save(MedicoCreateDTO dto){
        Usuario usuario = usuarioService.cadastrar(dto.email(), dto.senha(), Role.MEDICO);

        Medico medico = new Medico();

        medico.setNome(dto.nome());
        medico.setCrm(dto.crm());
        medico.setEspecialidade(dto.especialidade());
        medico.setValorConsulta(dto.valorConsulta());
        medico.setUsuario(usuario);

        medicoRepository.save(medico);

        return new MedicoDTO(medico);
    }

    public MedicoDTO editar(UUID id, MedicoUpdateDTO dto){
        Medico medico = medicoRepository.findByUsuarioId(id)
                .orElseThrow(() -> new RegraDeNegocioException("Não existe usuario com esse id: " + id));

        if(dto.nome() != null && !dto.nome().isBlank()){
            medico.setNome(dto.nome());
        }
        if(dto.crm() != null && !dto.crm().isBlank()){
            medico.setCrm(dto.crm());
        }
        if(dto.especialidade() != null && !dto.especialidade().isBlank()){
            medico.setEspecialidade(dto.especialidade());
        }
        if(dto.valorConsulta() != null){
            medico.setValorConsulta(dto.valorConsulta());
        }

        medicoRepository.save(medico);

        return new MedicoDTO(medico);
    }

    public void delete(UUID id){
        if(!medicoRepository.existsById(id)){
            throw new RegraDeNegocioException("Não existe médico com esse id: " + id);
        }

        medicoRepository.deleteById(id);
    }

    public List<MedicoDTO> findByQuantidadeConsultas(Integer quantidade,
                                                     StatusConsulta status){
        return medicoRepository.findByQuantidadeConsultas(quantidade, status);
    }
}
