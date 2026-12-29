package com.dsai.travelflux.controller;

import com.dsai.travelflux.model.Vuelo;
import com.dsai.travelflux.repository.VueloRepository;
import com.dsai.travelflux.repository.OfertaRepository;
import com.dsai.travelflux.dto.VueloForm;
import com.dsai.travelflux.service.ImageStorageService;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;
import com.dsai.travelflux.exception.VueloNotFoundException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RestController
@RequestMapping("/api/vuelos")
public class VueloController {

    private final VueloRepository vueloRepository;
    private final OfertaRepository ofertaRepository;
    private final ImageStorageService imageStorage;

    public VueloController(VueloRepository vueloRepository, OfertaRepository ofertaRepository, ImageStorageService imageStorage) {
        this.vueloRepository = vueloRepository;
        this.ofertaRepository = ofertaRepository;
        this.imageStorage = imageStorage;
    }

    // READ
    @GetMapping("/novedades")
    public List<Vuelo> obtenerNovedades() {
        return obtenerVuelos().stream().limit(4).toList();
    }

    // READ
    @GetMapping
    public List<Vuelo> obtenerVuelos() {
        return vueloRepository.findAll().stream().sorted(java.util.Comparator.comparing(Vuelo::getFechaPublicacion, java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder()))).toList();
    }

    // READ
    @Operation(
            summary = "Obtener un vuelo por ID",
            description = "Devuelve los detalles de un vuelo a partir de su identificador."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vuelo encontrado"),
            @ApiResponse(responseCode = "404", description = "Vuelo no encontrado")
    })
    @GetMapping("/{id}")
    public Vuelo obtenerVueloPorId(@PathVariable Long id) {
        return vueloRepository.findById(id)
                .orElseThrow(() -> new VueloNotFoundException(id));
    }

    // CREATE
    @Operation(summary = "Crear un vuelo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Vuelo creado")
    })
    @PostMapping(consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Vuelo crearVuelo(@RequestPart("datos") VueloForm form, @RequestPart(value = "imagen", required = false) MultipartFile imagen) {
        imageStorage.validate(imagen);
        Vuelo vuelo = desdeFormulario(form);
        vuelo.setImagenUrl(null);
        vuelo = vueloRepository.save(vuelo);
        String ruta = imageStorage.store(imagen, "vuelo", vuelo.getId());
        if (ruta != null) { vuelo.setImagenUrl(ruta); vuelo = vueloRepository.save(vuelo); }
        return vueloRepository.save(vuelo);
    }

    // UPDATE
    @Operation(summary = "Actualizar un vuelo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vuelo actualizado"),
            @ApiResponse(responseCode = "404", description = "Vuelo no encontrado")
    })
    @PutMapping(value = "/{id}", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    public Vuelo actualizarVuelo(
            @PathVariable Long id,
            @RequestPart("datos") VueloForm vueloActualizado,
            @RequestPart(value = "imagen", required = false) MultipartFile imagen) {

        Vuelo vuelo = vueloRepository.findById(id)
                .orElseThrow(() -> new VueloNotFoundException(id));
        if (imagen != null && !imagen.isEmpty()) imageStorage.validate(imagen);

        Vuelo v = desdeFormulario(vueloActualizado);
        vuelo.setOrigen(v.getOrigen()); vuelo.setDestino(v.getDestino()); vuelo.setPaisOrigen(v.getPaisOrigen());
        vuelo.setPaisDestino(v.getPaisDestino()); vuelo.setDuracion(v.getDuracion()); vuelo.setTipo(v.getTipo());
        vuelo.setAerolineas(v.getAerolineas()); vuelo.setCodigoOrigen(v.getCodigoOrigen()); vuelo.setCodigoDestino(v.getCodigoDestino());
        if (vueloActualizado.fechaPublicacion() != null) vuelo.setFechaPublicacion(vueloActualizado.fechaPublicacion());
        String oldImage = vuelo.getImagenUrl();
        String ruta = imageStorage.store(imagen, "vuelo", id);
        if (ruta != null) vuelo.setImagenUrl(ruta);
        Vuelo saved = vueloRepository.save(vuelo);
        if (ruta != null && !ruta.equals(oldImage)) imageStorage.delete(oldImage);
        return saved;
    }

    // DELETE
    @Operation(summary = "Eliminar un vuelo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Vuelo eliminado"),
            @ApiResponse(responseCode = "404", description = "Vuelo no encontrado")
    })
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void eliminarVuelo(@PathVariable Long id) {

        Vuelo vuelo = vueloRepository.findById(id)
                .orElseThrow(() -> new VueloNotFoundException(id));

        List<com.dsai.travelflux.model.Oferta> relatedOffers = ofertaRepository.findAllByVuelo_Id(id);
        relatedOffers.forEach(oferta -> imageStorage.delete(oferta.getImagenUrl()));
        ofertaRepository.deleteAll(relatedOffers);
        imageStorage.delete(vuelo.getImagenUrl());
        vueloRepository.delete(vuelo);
    }

    private Vuelo desdeFormulario(VueloForm f) {
        Vuelo v = new Vuelo(f.origen(), f.destino(), f.paisOrigen(), f.paisDestino(), f.duracion(), f.tipo(), f.aerolineas(), f.codigoOrigen(), f.codigoDestino(), null);
        v.setFechaPublicacion(f.fechaPublicacion() == null ? LocalDate.now() : f.fechaPublicacion());
        return v;
    }
}
