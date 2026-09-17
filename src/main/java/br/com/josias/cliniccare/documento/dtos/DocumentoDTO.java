package br.com.josias.cliniccare.documento.dtos;

import java.time.LocalDateTime;
import java.util.UUID;

public record DocumentoDTO(UUID id,
                           String nomeOriginal,
                           String urlS3,
                           LocalDateTime dataUpload) {
}
