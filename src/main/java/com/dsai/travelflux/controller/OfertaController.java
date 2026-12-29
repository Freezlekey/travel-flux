package com.dsai.travelflux.controller;

import com.dsai.travelflux.dto.OfertaRequest;
import com.dsai.travelflux.exception.HotelNotFoundException;
import com.dsai.travelflux.exception.VueloNotFoundException;
import com.dsai.travelflux.model.Oferta;
import com.dsai.travelflux.repository.OfertaRepository;
import com.dsai.travelflux.repository.HotelRepository;
import com.dsai.travelflux.repository.VueloRepository;
import com.dsai.travelflux.repository.TipoDescansoRepository;
import com.dsai.travelflux.model.TipoDescanso;
import com.dsai.travelflux.dto.OfertaForm;
import com.dsai.travelflux.service.ImageStorageService;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RestController
@RequestMapping("/api/ofertas")
public class OfertaController {

    private final OfertaRepository ofertaRepository;
    private final HotelRepository hotelRepository;
    private final VueloRepository vueloRepository;
    private final TipoDescansoRepository tipoRepository;
    private final ImageStorageService imageStorage;

    public OfertaController(
            OfertaRepository ofertaRepository,
            HotelRepository hotelRepository,
            VueloRepository vueloRepository,
            TipoDescansoRepository tipoRepository,
            ImageStorageService imageStorage) {

        this.ofertaRepository = ofertaRepository;
        this.hotelRepository = hotelRepository;
        this.vueloRepository = vueloRepository;
        this.tipoRepository = tipoRepository;
        this.imageStorage = imageStorage;
    }

    // Obtener todas las ofertas
    @GetMapping
    public List<Oferta> obtenerOfertas() {
        return ofertaRepository.findAll().stream().sorted(java.util.Comparator.comparing(Oferta::getFechaPublicacion, java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder()))).toList();
    }

    @GetMapping("/novedades") public List<Oferta> novedades() { return obtenerOfertas().stream().limit(4).toList(); }

    // Obtener una oferta por ID
    @GetMapping("/{id}")
    public Oferta obtenerOfertaPorId(@PathVariable Long id) {
        return ofertaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Oferta no encontrada con ID: " + id
                ));
    }

    // Crear una oferta
    @PostMapping(consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Oferta crearOferta(@RequestPart("datos") OfertaForm request, @RequestPart(value = "imagen", required = false) MultipartFile imagen) {
        imageStorage.validate(imagen);

        Oferta oferta = new Oferta();

        oferta.setDestino(request.destino());
        oferta.setDescuento(request.descuento());
        oferta.setFechaInicio(request.fechaInicio());
        oferta.setFechaFin(request.fechaFin());
        oferta.setDescripcion(request.descripcion());
        oferta.setFechaPublicacion(request.fechaPublicacion() == null ? LocalDate.now() : request.fechaPublicacion());
        oferta.setTiposDescanso(resolverTipos(request.tiposDescansoIds()));

        oferta.setHotel(
                hotelRepository.findById(request.hotelId())
                        .orElseThrow(() ->
                                new HotelNotFoundException(request.hotelId()))
        );

        oferta.setVuelo(
                vueloRepository.findById(request.vueloId())
                        .orElseThrow(() ->
                                new VueloNotFoundException(request.vueloId()))
        );

        oferta = ofertaRepository.save(oferta);
        String ruta = imageStorage.store(imagen, "oferta", oferta.getId());
        if (ruta != null) oferta.setImagenUrl(ruta);
        return ofertaRepository.save(oferta);
    }

    // Actualizar una oferta
    @PutMapping(value = "/{id}", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public Oferta actualizarOferta(
            @PathVariable Long id,
            @RequestPart("datos") OfertaForm request,
            @RequestPart(value = "imagen", required = false) MultipartFile imagen) {

        Oferta oferta = ofertaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Oferta no encontrada con ID: " + id
                ));
        if (imagen != null && !imagen.isEmpty()) imageStorage.validate(imagen);

        oferta.setDestino(request.destino());
        oferta.setDescuento(request.descuento());
        oferta.setFechaInicio(request.fechaInicio());
        oferta.setFechaFin(request.fechaFin());
        oferta.setDescripcion(request.descripcion());
        oferta.setTiposDescanso(resolverTipos(request.tiposDescansoIds()));
        if (request.fechaPublicacion() != null) oferta.setFechaPublicacion(request.fechaPublicacion());

        oferta.setHotel(
                hotelRepository.findById(request.hotelId())
                        .orElseThrow(() ->
                                new HotelNotFoundException(request.hotelId()))
        );

        oferta.setVuelo(
                vueloRepository.findById(request.vueloId())
                        .orElseThrow(() ->
                                new VueloNotFoundException(request.vueloId()))
        );

        String oldImage = oferta.getImagenUrl();
        String ruta = imageStorage.store(imagen, "oferta", id);
        if (ruta != null) oferta.setImagenUrl(ruta);
        Oferta saved = ofertaRepository.save(oferta);
        if (ruta != null && !ruta.equals(oldImage)) imageStorage.delete(oldImage);
        return saved;
    }

    // Eliminar una oferta
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarOferta(@PathVariable Long id) {

        Oferta oferta = ofertaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Oferta no encontrada con ID: " + id
                ));

        imageStorage.delete(oferta.getImagenUrl());
        ofertaRepository.delete(oferta);
    }

    private Set<TipoDescanso> resolverTipos(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) return new java.util.LinkedHashSet<>();
        return new java.util.LinkedHashSet<>(tipoRepository.findAllById(ids));
    }
}
