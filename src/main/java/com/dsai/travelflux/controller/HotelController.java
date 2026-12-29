package com.dsai.travelflux.controller;

import com.dsai.travelflux.exception.HotelNotFoundException;
import com.dsai.travelflux.repository.HotelRepository;
import com.dsai.travelflux.repository.OfertaRepository;
import com.dsai.travelflux.repository.TipoDescansoRepository;
import com.dsai.travelflux.model.TipoDescanso;
import com.dsai.travelflux.dto.HotelForm;
import com.dsai.travelflux.service.ImageStorageService;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import java.util.Set;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import com.dsai.travelflux.model.Hotel;

import java.util.List;

@RestController
@RequestMapping("/api/hoteles")
public class HotelController {

    private final HotelRepository hotelRepository;
    private final OfertaRepository ofertaRepository;
    private final TipoDescansoRepository tipoRepository;
    private final ImageStorageService imageStorage;

    public HotelController(HotelRepository hotelRepository, OfertaRepository ofertaRepository, TipoDescansoRepository tipoRepository, ImageStorageService imageStorage) {
        this.hotelRepository = hotelRepository;
        this.ofertaRepository = ofertaRepository;
        this.tipoRepository = tipoRepository;
        this.imageStorage = imageStorage;
    }

    // READ
    @GetMapping("/novedades")
    public List<Hotel> obtenerNovedades() {
        return obtenerHoteles().stream().limit(4).toList();
    }

    // READ
    @GetMapping
    public List<Hotel> obtenerHoteles() {
        return hotelRepository.findAll().stream().sorted(java.util.Comparator.comparing(Hotel::getFechaPublicacion, java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder()))).toList();
    }

    // READ
    @Operation(
            summary = "Obtener un hotel por ID",
            description = "Devuelve los detalles de un hotel a partir de su identificador."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Hotel encontrado"),
            @ApiResponse(responseCode = "404", description = "Hotel no encontrado")
    })

    @GetMapping("/{id}")
    public ResponseEntity<Hotel> obtenerHotel(@PathVariable Long id) {
        return hotelRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // CREATE
    @Operation(summary = "Crear un hotel")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Hotel creado")
    })
    @PostMapping(consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Hotel crearHotel(@RequestPart("datos") HotelForm form, @RequestPart(value = "imagen", required = false) MultipartFile imagen) {
        imageStorage.validate(imagen);
        Hotel hotel = new Hotel(form.nombre(), form.ubicacion(), form.estrellas(), form.descripcion(), form.historia(), null, form.popularidad(), form.urlOficial());
        hotel.setFechaPublicacion(form.fechaPublicacion() == null ? LocalDate.now() : form.fechaPublicacion());
        hotel.setTiposDescanso(resolverTipos(form.tiposDescansoIds()));
        hotel = hotelRepository.save(hotel);
        String ruta = imageStorage.store(imagen, "hotel", hotel.getId());
        if (ruta != null) { hotel.setImagenUrl(ruta); hotel = hotelRepository.save(hotel); }
        return hotelRepository.save(hotel);
    }

    // UPDATE
    @Operation(summary = "Actualizar un hotel")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Hotel actualizado"),
            @ApiResponse(responseCode = "404", description = "Hotel no encontrado")
    })
    @PutMapping(value = "/{id}", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public Hotel actualizarHotel(
            @PathVariable Long id,
            @RequestPart("datos") HotelForm hotelActualizado,
            @RequestPart(value = "imagen", required = false) MultipartFile imagen) {

        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new HotelNotFoundException(id));
        if (imagen != null && !imagen.isEmpty()) imageStorage.validate(imagen);

        hotel.setNombre(hotelActualizado.nombre()); hotel.setUbicacion(hotelActualizado.ubicacion());
        hotel.setEstrellas(hotelActualizado.estrellas()); hotel.setDescripcion(hotelActualizado.descripcion());
        hotel.setHistoria(hotelActualizado.historia()); hotel.setPopularidad(hotelActualizado.popularidad());
        hotel.setUrlOficial(hotelActualizado.urlOficial()); hotel.setTiposDescanso(resolverTipos(hotelActualizado.tiposDescansoIds()));
        if (hotelActualizado.fechaPublicacion() != null) hotel.setFechaPublicacion(hotelActualizado.fechaPublicacion());
        String oldImage = hotel.getImagenUrl();
        String ruta = imageStorage.store(imagen, "hotel", id);
        if (ruta != null) hotel.setImagenUrl(ruta);
        Hotel saved = hotelRepository.save(hotel);
        if (ruta != null && !ruta.equals(oldImage)) imageStorage.delete(oldImage);
        return saved;
    }

    // DELETE
    @Operation(summary = "Eliminar un hotel")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Hotel eliminado"),
            @ApiResponse(responseCode = "404", description = "Hotel no encontrado")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void eliminarHotel(@PathVariable Long id) {

        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new HotelNotFoundException(id));

        List<com.dsai.travelflux.model.Oferta> relatedOffers = ofertaRepository.findAllByHotel_Id(id);
        relatedOffers.forEach(oferta -> imageStorage.delete(oferta.getImagenUrl()));
        ofertaRepository.deleteAll(relatedOffers);
        imageStorage.delete(hotel.getImagenUrl());
        hotelRepository.delete(hotel);
    }

    private Set<TipoDescanso> resolverTipos(Set<Long> ids) {
        if (ids == null || ids.isEmpty()) return new java.util.LinkedHashSet<>();
        return new java.util.LinkedHashSet<>(tipoRepository.findAllById(ids));
    }

}
