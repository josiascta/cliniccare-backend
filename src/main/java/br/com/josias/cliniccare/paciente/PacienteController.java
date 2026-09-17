package br.com.josias.cliniccare.paciente;

import br.com.josias.cliniccare.core.dto.PageDTO;
import br.com.josias.cliniccare.paciente.dto.PacienteCreateDTO;
import br.com.josias.cliniccare.paciente.dto.PacienteDTO;
import br.com.josias.cliniccare.paciente.dto.PacienteUpdateDTO;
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
import java.util.Map;

@RestController
@RequestMapping("/pacientes")
@RequiredArgsConstructor
public class PacienteController {

    private final PacienteService pacienteService;

    @GetMapping
    public ResponseEntity<PageDTO<PacienteDTO>> findAllDTO(Pageable pageable){
        Page<PacienteDTO> page = pacienteService.findAllDTO(pageable);

        return ResponseEntity.ok(new PageDTO<>(page));
    }

    @GetMapping("/me")
    public ResponseEntity<PacienteDTO> findByIdDTO(@AuthenticationPrincipal Usuario usuario){
        return ResponseEntity.ok(pacienteService.findByIdDTO(usuario.getId()));
    }

    @PostMapping
    public ResponseEntity<PacienteDTO> save(@Valid @RequestBody PacienteCreateDTO dto){
        return ResponseEntity.status(HttpStatus.CREATED).body(pacienteService.save(dto));
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deletar(@AuthenticationPrincipal Usuario usuario){
        pacienteService.deletar(usuario.getId());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/me")
    public ResponseEntity<PacienteDTO> editar(@AuthenticationPrincipal Usuario usuario, @RequestBody PacienteUpdateDTO dto){
        return ResponseEntity.ok(pacienteService.editar(usuario.getId(), dto));
    }

    @GetMapping("/faixaEtaria")
    public ResponseEntity<Map<String, List<PacienteDTO>>> getPorFaixaEtaria(){
        return ResponseEntity.ok(pacienteService.agruparPorIdade());
    }



}
