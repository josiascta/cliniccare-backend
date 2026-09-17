package br.com.josias.cliniccare.core.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.util.UUID;

@Service
public class S3StorageService {

    private final S3Client s3Client;

    @Value("${aws.s3.bucket}")
    private String bucketName;

    @Value("${aws.s3.endpoint}")
    private String s3Endpoint;

    public S3StorageService(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    public String uploadFile(MultipartFile file) {
        try {
            // 1. Gera um nome único
            String extension = extractExtension(file.getOriginalFilename());
            // A IDE é esperta: concatenar UUID com String já invoca o toString implicitamente.
            String uniqueFileName = UUID.randomUUID() + extension;

            // 2. Monta a requisição do S3
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(uniqueFileName)
                    .contentType(file.getContentType())
                    .build();

            // 3. Obtém o Stream de bytes e envia (injetando)
            s3Client.putObject(
                    putObjectRequest, 
                    RequestBody.fromInputStream(file.getInputStream(), file.getSize())
            );

            // 4. Formata a URL pública de devolução
            return String.format("%s/%s/%s", s3Endpoint, bucketName, uniqueFileName);

        } catch (IOException e) {
            throw new RuntimeException("Erro ao extrair pacote de bytes do arquivo PDF", e);
        } catch (Exception e) {
            throw new RuntimeException("Erro genérico ao tentar subir o arquivo para nuvem S3", e);
        }
    }

    private String extractExtension(String originalFilename) {
        if (originalFilename != null && originalFilename.contains(".")) {
            // Volta com a extensão (ex: .pdf, .png)
            return originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        return "";
    }
}
