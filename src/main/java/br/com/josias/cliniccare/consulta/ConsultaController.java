package br.com.josias.cliniccare.consulta;

import br.com.josias.cliniccare.consulta.dto.ConsultaCreateDTO;
import br.com.josias.cliniccare.consulta.dto.ConsultaDTO;
import br.com.josias.cliniccare.consulta.dto.ConsultaResumoDTO;
import br.com.josias.cliniccare.prontuario.dto.ProntuarioCreateDTO;
import br.com.josias.cliniccare.prontuario.dto.ProntuarioDTO;
import br.com.josias.cliniccare.usuario.Usuario;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/consultas")
@RequiredArgsConstructor
public class ConsultaController {

    private final ConsultaService consultaService;

    @GetMapping("/{id}")
    public ResponseEntity<ConsultaDTO> findByIdMedicoPaciente(@PathVariable UUID id){
        return ResponseEntity.ok(consultaService.findByIdMedicoPaciente(id));
    }

    @PostMapping
    public ResponseEntity<ConsultaDTO> save(@Valid @RequestBody ConsultaCreateDTO dto){
        return ResponseEntity.status(HttpStatus.CREATED).body(consultaService.save(dto));
    }

    @GetMapping("/medico/me/futuras")
    public ResponseEntity<List<ConsultaResumoDTO>> findAllAgendadasByMedicoId(@AuthenticationPrincipal Usuario usuario){
        return ResponseEntity.ok(consultaService.findAllAgendadasByMedicoId(usuario.getId()));
    }

    @GetMapping("/medico/me/faturamentoMensal")
    public ResponseEntity<BigDecimal> faturamentoMesAtual(@AuthenticationPrincipal Usuario usuario){
        return ResponseEntity.ok(consultaService
                                    .faturamentoMesAtual(usuario.getId()));
    }

    @GetMapping("/paciente/me/maisCara")
    public ResponseEntity<ConsultaDTO> getConsultaMaisCara(@AuthenticationPrincipal Usuario usuario){
        return ResponseEntity.ok(consultaService.getConsultaMaisCara(usuario.getId()));
    }

    @PostMapping("/{id}/finalizar")
    public ResponseEntity<ProntuarioDTO> finalizarConsulta(@PathVariable UUID id,
                                                           @RequestBody ProntuarioCreateDTO dto){
        return ResponseEntity.status(HttpStatus.CREATED).body(consultaService.finalizarConsulta(id, dto));
    }

    @PostMapping("/{idConsulta}/realizarPagamento")
    public ResponseEntity<Void> realizarPagamento(@PathVariable UUID idConsulta, String tipoDePagamento){
        consultaService.realizarPagamento(idConsulta, tipoDePagamento);

        return ResponseEntity.noContent().build();
    }
}

