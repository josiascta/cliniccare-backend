package br.com.josias.cliniccare.medico;

import br.com.josias.cliniccare.consulta.enums.StatusConsulta;
import br.com.josias.cliniccare.core.dto.PageDTO;
import br.com.josias.cliniccare.medico.dto.MedicoCreateDTO;
import br.com.josias.cliniccare.medico.dto.MedicoDTO;
import br.com.josias.cliniccare.medico.dto.MedicoUpdateDTO;
import br.com.josias.cliniccare.usuario.Usuario;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/medicos")
@RequiredArgsConstructor
public class MedicoController {

    private final MedicoService medicoService;

    @GetMapping
    public ResponseEntity<PageDTO<MedicoDTO>> findAllDTO(Pageable pageable){
        Page<MedicoDTO> page = medicoService.findAllDTO(pageable);

        return ResponseEntity.ok(new PageDTO<>(page));
    }

    @GetMapping("/id")
    public ResponseEntity<MedicoDTO> findByIdDTO(@AuthenticationPrincipal Usuario usuario){
        return ResponseEntity.ok(medicoService.findByIdDTO(usuario.getId()));
    }

    @PostMapping
    public ResponseEntity<MedicoDTO> save(@Valid @RequestBody MedicoCreateDTO dto){
        return ResponseEntity.status(HttpStatus.CREATED).body(medicoService.save(dto));
    }

    @PatchMapping
    public ResponseEntity<MedicoDTO> editar(@AuthenticationPrincipal
                                                Usuario usuario,
                                            @Valid
                                            @RequestBody
                                            MedicoUpdateDTO dto){

        return ResponseEntity.ok(medicoService.editar(usuario.getId(), dto));
    }

    @DeleteMapping("/id")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal
                                           Usuario usuario){
        medicoService.delete(usuario.getId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/mais-requisitados")
    public ResponseEntity<List<MedicoDTO>> findByQuantidadeConsultas(@RequestParam Integer quantidade,
                                                     @RequestParam StatusConsulta status){
        return ResponseEntity.ok(medicoService.findByQuantidadeConsultas(quantidade, status));
    }
}
