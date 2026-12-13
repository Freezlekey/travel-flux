package com.dsai.travelflux.dto;

import java.time.LocalDate;
import java.util.Set;

public record HotelForm(String nombre, String ubicacion, int estrellas, String descripcion,
                        String historia, String popularidad, String urlOficial,
                        LocalDate fechaPublicacion, Set<Long> tiposDescansoIds) {}
