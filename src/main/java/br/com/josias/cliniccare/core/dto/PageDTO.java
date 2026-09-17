package br.com.josias.cliniccare.core.dto;

import org.springframework.data.domain.Page;

import java.util.List;

public record PageDTO<T>(List<T> conteudo,
                         int paginaAtual,
                         int totalPaginas,
                         long totalElements) {
    public PageDTO(Page<T> page){
        this(page.getContent(),
                page.getNumber(),
                page.getTotalPages(),
                page.getTotalElements());
    }
}
