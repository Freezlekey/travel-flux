package com.dsai.travelflux.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinTable;
import jakarta.persistence.JoinColumn;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
public class Hotel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String ubicacion;
    private int estrellas;
    @Column(length = 2000)
    private String descripcion;
    @Column(length = 2000)
    private String historia;
    private String imagenUrl;
    @Column(length = 2000)
    private String popularidad;
    @Column(length = 2048)
    private String urlOficial;
    private LocalDate fechaPublicacion = LocalDate.now();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "hotel_tipo_descanso",
            joinColumns = @JoinColumn(name = "hotel_id"),
            inverseJoinColumns = @JoinColumn(name = "tipo_descanso_id"))
    private Set<TipoDescanso> tiposDescanso = new LinkedHashSet<>();

    public Hotel() {
    }

    public Hotel(String nombre, String ubicacion, int estrellas,
                 String descripcion, String historia, String imagenUrl,
                 String popularidad, String urlOficial) {
        this.nombre = nombre;
        this.ubicacion = ubicacion;
        this.estrellas = estrellas;
        this.descripcion = descripcion;
        this.historia = historia;
        this.imagenUrl = imagenUrl;
        this.popularidad = popularidad;
        this.urlOficial = urlOficial;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public int getEstrellas() {
        return estrellas;
    }

    public void setEstrellas(int estrellas) {
        this.estrellas = estrellas;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getHistoria() {
        return historia;
    }

    public void setHistoria(String historia) {
        this.historia = historia;
    }

    public String getImagenUrl() {
        return imagenUrl;
    }

    public void setImagenUrl(String imagenUrl) {
        this.imagenUrl = imagenUrl;
    }

    public String getPopularidad() {
        return popularidad;
    }

    public void setPopularidad(String popularidad) {
        this.popularidad = popularidad;
    }

    public String getUrlOficial() {
        return urlOficial;
    }

    public void setUrlOficial(String urlOficial) {
        this.urlOficial = urlOficial;
    }

    public LocalDate getFechaPublicacion() { return fechaPublicacion; }
    public void setFechaPublicacion(LocalDate fechaPublicacion) { this.fechaPublicacion = fechaPublicacion; }
    public Set<TipoDescanso> getTiposDescanso() { return tiposDescanso; }
    public void setTiposDescanso(Set<TipoDescanso> tiposDescanso) { this.tiposDescanso = tiposDescanso; }
}
