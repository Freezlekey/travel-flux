package com.dsai.travelflux.controller;

import com.dsai.travelflux.model.TipoDescanso;
import com.dsai.travelflux.repository.TipoDescansoRepository;
import com.dsai.travelflux.repository.HotelRepository;
import com.dsai.travelflux.repository.OfertaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/tipos-descanso")
public class TipoDescansoController {
    private final TipoDescansoRepository repository;
    private final HotelRepository hotels;
    private final OfertaRepository offers;
    public TipoDescansoController(TipoDescansoRepository repository, HotelRepository hotels, OfertaRepository offers) { this.repository = repository; this.hotels = hotels; this.offers = offers; }
    @GetMapping public List<TipoDescanso> all() { return repository.findAll(); }
    @GetMapping("/{id}") public TipoDescanso one(@PathVariable Long id) { return repository.findById(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND)); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public TipoDescanso create(@RequestBody TipoDescanso entity) { entity.setId(null); return repository.save(entity); }
    @PutMapping("/{id}") public TipoDescanso update(@PathVariable Long id, @RequestBody TipoDescanso input) {
        TipoDescanso entity = repository.findById(id).orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND));
        entity.setNombre(input.getNombre()); entity.setDescripcion(input.getDescripcion()); return repository.save(entity);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) {
        if (!repository.existsById(id)) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.NOT_FOUND);
        if (hotels.existsByTiposDescanso_Id(id) || offers.existsByTiposDescanso_Id(id)) throw new org.springframework.web.server.ResponseStatusException(HttpStatus.CONFLICT, "El tipo está asociado a hoteles u ofertas.");
        repository.deleteById(id);
    }
}
