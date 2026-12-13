package com.dsai.travelflux.dto;

import java.time.LocalDate;
import java.util.Set;

public record OfertaForm(String destino, int descuento, String fechaInicio, String fechaFin,
                         String descripcion, Long hotelId, Long vueloId,
                         LocalDate fechaPublicacion, Set<Long> tiposDescansoIds) {}
