package br.com.josias.cliniccare.documento;

import br.com.josias.cliniccare.core.exception.RegraDeNegocioException;
import br.com.josias.cliniccare.core.storage.S3StorageService;
import br.com.josias.cliniccare.paciente.Paciente;
import br.com.josias.cliniccare.paciente.PacienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentoService {

    private final PacienteRepository pacienteRepository;
    private final S3StorageService s3StorageService;
    private final DocumentoRepository documentoRepository;

    public Documento salvarDocumento(UUID pacienteId, MultipartFile arquivo){
        Paciente paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new RegraDeNegocioException("paciente não econtrado"));

        String urlS3 = s3StorageService.uploadFile(arquivo);

        Documento documento = new Documento();

        documento.setNomeOriginal(arquivo.getOriginalFilename());
        documento.setPaciente(paciente);
        documento.setUrlS3(urlS3);
        documento.setDataUpload(LocalDateTime.now());

        return documentoRepository.save(documento);
    }
}
