package com.sistemaGestion.api.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.config.EnableSpringDataWebSupport;

import static org.springframework.data.web.config.EnableSpringDataWebSupport.PageSerializationMode.VIA_DTO;

/**
 * Serializa Page&lt;T&gt; con un formato JSON estable:
 * { "content": [...], "page": { "size", "number", "totalElements", "totalPages" } }
 * en lugar de volcar la estructura interna de PageImpl (que Spring Data no garantiza).
 */
@Configuration
@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)
public class PaginacionConfig {
}
