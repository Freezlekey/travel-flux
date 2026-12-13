package com.dsai.travelflux.dto;

import java.time.LocalDate;

public record VueloForm(String origen, String destino, String paisOrigen, String paisDestino,
                        String duracion, String tipo, String aerolineas, String codigoOrigen,
                        String codigoDestino, LocalDate fechaPublicacion) {}
