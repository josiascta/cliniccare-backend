package br.com.josias.cliniccare.prontuario;

import br.com.josias.cliniccare.consulta.Consulta;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Prontuario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String diagnostico;

    private String prescricao;

    @OneToOne
    @JoinColumn(name = "consulta_id", unique = true)
    private Consulta consulta;
}
