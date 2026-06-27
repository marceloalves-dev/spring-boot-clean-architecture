package com.example.application.dto;

import java.util.List;

// Abstracao de pagina propria da application: NAO usamos org.springframework.data.domain.Page
// aqui (esse tipo e do Spring Data e fica preso na infra). Assim o dominio/application nao
// dependem do framework de persistencia.
public record PageResult<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
