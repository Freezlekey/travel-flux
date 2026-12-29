package com.dsai.travelflux.config;

import com.dsai.travelflux.model.Hotel;
import com.dsai.travelflux.repository.HotelRepository;
import com.dsai.travelflux.model.Vuelo;
import com.dsai.travelflux.repository.VueloRepository;
import com.dsai.travelflux.model.Oferta;
import com.dsai.travelflux.repository.OfertaRepository;
import com.dsai.travelflux.repository.TipoDescansoRepository;
import com.dsai.travelflux.model.TipoDescanso;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.LocalDate;
import java.util.Comparator;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(
            HotelRepository hotelRepository,
            VueloRepository vueloRepository,
            OfertaRepository ofertaRepository,
            TipoDescansoRepository tipoRepository) {

        return args -> {
            boolean initializeHotels = hotelRepository.count() == 0;
            boolean initializeFlights = vueloRepository.count() == 0;
            boolean initializeOffers = ofertaRepository.count() == 0;

            if (initializeHotels) {
                hotelRepository.save(new Hotel(
                        "Hotel Mediterráneo",
                        "Guardamar del Segura, España",
                        4,
                        "Alojamiento vacacional cerca de la costa de Alicante, pensado para combinar la playa con una visita a Guardamar del Segura. Cuenta con habitaciones cómodas y zonas comunes para descansar después de recorrer la localidad.",
                        "El Hotel Mediterráneo forma parte de la oferta turística de Guardamar del Segura, localidad conocida por sus playas y su entorno mediterráneo. Su propuesta se orienta a quienes buscan alojarse cerca del mar y tener a mano los servicios y lugares de interés de la zona.",
                        "/images/hotels/hotel-mediterraneo.jpg",
                        "Atrae a viajeros que quieren alojarse cerca del mar. Su ubicación, las zonas comunes y los servicios para estancias vacacionales también lo hacen adecuado para viajes en pareja o en familia.",
                        ""
                ));

                hotelRepository.save(new Hotel(
                        "Hotel Costa Azul",
                        "Palma de Mallorca, España",
                        4,
                        "Hotel de cuatro estrellas frente al Paseo Marítimo de Palma de Mallorca, con vistas al puerto y a la bahía. Ofrece habitaciones con distintas orientaciones y servicios para disfrutar de una estancia urbana junto al mar.",
                        "El Hotel Costa Azul forma parte de la oferta turística de Palma y se encuentra frente al Paseo Marítimo, junto al puerto. Su ambiente mediterráneo y su proximidad al mar permiten acceder cómodamente a distintas zonas de la ciudad.",
                        "/images/hotels/hotel-costa-azul.jpg",
                        "Destaca por su ubicación frente al mar y sus vistas a la bahía de Palma. La piscina, el gimnasio, la sauna y el aparcamiento complementan la estancia.",
                        "https://www.hotelcostaazul.es/"
                ));

                hotelRepository.save(new Hotel(
                        "The Plaza Hotel",
                        "Nueva York, Estados Unidos",
                        5,
                        "Hotel de lujo de cinco estrellas en Fifth Avenue, junto a Central Park South. Sus habitaciones y suites, espacios para eventos y servicios de bienestar se encuentran en pleno corazón de Manhattan.",
                        "The Plaza Hotel forma parte de la historia hotelera de Nueva York. Su edificio actual abrió sus puertas en 1907 y, desde entonces, el hotel ha estado ligado a la vida social y cultural de la ciudad.",
                        "/images/hotels/plaza-hotel.jpg",
                        "Es conocido por su arquitectura histórica, sus espacios elegantes y su ubicación junto a Central Park. También ha aparecido en películas y otros acontecimientos culturales de Nueva York.",
                        "https://www.theplazany.com/"
                ));

                hotelRepository.save(new Hotel(
                        "Hotel Imperial",
                        "Viena, Austria",
                        5,
                        "Hotel de lujo de cinco estrellas en la Ringstrasse, en el centro de Viena. Conserva interiores de estilo imperial y ofrece habitaciones y suites con servicios orientados a una estancia especial.",
                        "El Hotel Imperial ocupa un palacio del siglo XIX que fue residencia del duque Philipp de Württemberg. Convertido en hotel, abrió sus puertas en 1873 con motivo de la Exposición Universal de Viena y mantiene su carácter histórico hasta hoy.",
                        "/images/hotels/hotel-imperial.jpg",
                        "Su arquitectura imperial, sus interiores históricos y su ubicación céntrica atraen a quienes buscan una estancia con historia. El hotel combina esos espacios con restaurantes y servicios actuales.",
                        "https://www.marriott.com/en-us/hotels/vieil-hotel-imperial-a-luxury-collection-hotel-vienna/overview/"
                ));

                hotelRepository.save(new Hotel(
                        "Hotel Mar",
                        "Ibiza, España",
                        3,
                        "Complejo vacacional de tres estrellas en la bahía de San Antonio, Ibiza. Reúne dos edificios junto al mar, con piscinas para adultos y niños, restaurante, bar y actividades para los huéspedes.",
                        "El complejo azuLine Hotel Mar Amantis está formado por Mar Amantis, en primera línea de playa, y Mar Amantis II, situado a unos 50 metros. Ambos edificios comparten instalaciones y servicios para las vacaciones en la isla.",
                        "/images/hotels/azuline-hotel.jpg",
                        "Su ubicación en la bahía y las instalaciones compartidas lo convierten en una opción práctica para vacaciones familiares junto al mar. Cuenta con piscinas, actividades y servicios para distintas edades.",
                        "https://www.azulinehotels.com/"
                ));

                hotelRepository.save(new Hotel(
                        "Grand Hotel Central",
                        "Barcelona, España",
                        5,
                        "Hotel de cinco estrellas en Via Laietana, entre el Barrio Gótico y El Born. Combina un edificio histórico con habitaciones contemporáneas, una terraza panorámica y piscina en la azotea.",
                        "El Grand Hotel Central ocupa un edificio de la década de 1920 en el centro de Barcelona. Tras una renovación y reapertura en 2024, conserva elementos de su historia y los combina con espacios y servicios actuales.",
                        "/images/hotels/grand-hotel-central.jpg",
                        "Destaca por su ubicación entre barrios históricos y por su terraza con piscina infinita y vistas panorámicas de Barcelona. También ofrece restaurante, bares y espacios de bienestar.",
                        "https://www.grandhotelcentral.com/"
                ));

                hotelRepository.save(new Hotel(
                        "Eurostars Hotel Real",
                        "Santander, España",
                        5,
                        "Hotel histórico de cinco estrellas en una colina frente a la bahía de Santander, cerca de la Playa de los Peligros. Sus habitaciones exteriores, jardines y terrazas aprovechan las vistas al mar.",
                        "El Eurostars Hotel Real abrió sus puertas en 1917 y forma parte de la historia de Santander. Su arquitectura clásica y su ubicación entre el centro histórico y El Sardinero reflejan la tradición turística de la ciudad.",
                        "/images/hotels/eurostars-hotel.jpg",
                        "Es conocido por su arquitectura clásica, sus vistas a la bahía y sus espacios gastronómicos. El hotel combina el estilo histórico con instalaciones actuales para estancias y eventos.",
                        "https://www.eurostarshotels.com/"
                ));

                hotelRepository.save(new Hotel(
                        "The Palace, a Luxury Collection Hotel",
                        "Madrid, España",
                        5,
                        "Hotel de lujo de cinco estrellas frente a la Fuente de Neptuno, en el centro histórico de Madrid. Sus habitaciones, espacios gastronómicos y salones se encuentran cerca del Prado, el Thyssen-Bornemisza y el Reina Sofía.",
                        "The Palace abrió sus puertas en 1912 y forma parte de la vida cultural de Madrid. Tras una renovación, combina su fachada clásica y su cúpula histórica de vidrieras con un diseño y servicios contemporáneos.",
                        "/images/hotels/palace-madrid.jpg",
                        "Su ubicación en el Triángulo del Arte, su arquitectura clásica y la cúpula de vidrieras son algunos de sus rasgos más reconocibles. También dispone de espacios para gastronomía, reuniones y eventos.",
                        "https://www.thepalacehotelmadrid.com/"
                ));
            }

            if (initializeFlights) {
                vueloRepository.save(new Vuelo(
                        "Madrid", "Alicante",
                        "España", "España",
                        "1h 10min", "Directo",
                        "Iberia, Air Europa",
                        "MAD", "ALC", "images/MA.png"
                ));

                vueloRepository.save(new Vuelo(
                        "Barcelona", "Roma",
                        "España", "Italia",
                        "1h 55min", "Directo",
                        "ITA Airways, Ryanair, Vueling, Wizz Air Malta",
                        "BCN", "FCO", "images/BR.png"
                ));

                vueloRepository.save(new Vuelo(
                        "Madrid", "París",
                        "España", "Francia",
                        "2h 05min", "Directo",
                        "Air France, Iberia",
                        "MAD", "CDG", "images/MP.png"
                ));

                vueloRepository.save(new Vuelo(
                        "Valencia", "Londres",
                        "España", "Reino Unido",
                        "2h 35min", "Directo",
                        "Vueling, easyJet, Wizz Air UK",
                        "VLC", "LGW", "images/VL.png"
                ));
            }

            if (initializeOffers) {

                Hotel hotelAlicante = hotelRepository.findAll().stream()
                        .filter(h -> h.getNombre().equals("Hotel Mediterráneo"))
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException(
                                "No se encontró el Hotel Mediterráneo"
                        ));

                Vuelo vueloAlicante = vueloRepository.findAll().stream()
                        .filter(v -> v.getOrigen().equals("Madrid")
                                && v.getDestino().equals("Alicante"))
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException(
                                "No se encontró el vuelo Madrid - Alicante"
                        ));
                ofertaRepository.save(new Oferta(
                        "Alicante",
                        20,
                        "2026-06-01",
                        "2026-06-30",
                        "Oferta de viaje a Alicante con un 20% de descuento.",
                        hotelAlicante,
                        vueloAlicante,
                        "/images/hotels/hotel-mediterraneo.jpg"
                ));
                Hotel hotelRoma = hotelRepository.findAll().stream()
                        .filter(h -> h.getNombre().equals("The Plaza Hotel"))
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException(
                                "No se encontró The Plaza Hotel"
                        ));

                Vuelo vueloRoma = vueloRepository.findAll().stream()
                        .filter(v -> v.getOrigen().equals("Barcelona")
                                && v.getDestino().equals("Roma"))
                        .findFirst()
                        .orElseThrow(() -> new RuntimeException(
                                "No se encontró el vuelo Barcelona - Roma"
                        ));
                ofertaRepository.save(new Oferta(
                        "Roma",
                        15,
                        "2026-07-10",
                        "2026-07-25",
                        "Oferta de viaje a Roma con un 15% de descuento.",
                        hotelRoma,
                        vueloRoma,
                        "/images/hotels/plaza-hotel.jpg"
                ));
            }

            if (tipoRepository.count() == 0) {
                tipoRepository.save(new TipoDescanso("Playa", "Vacaciones junto al mar y actividades costeras."));
                tipoRepository.save(new TipoDescanso("Cultural", "Escapadas centradas en museos, historia y patrimonio."));
                tipoRepository.save(new TipoDescanso("Urbano", "Estancias para descubrir ciudades y su gastronomía."));
                tipoRepository.save(new TipoDescanso("Familiar", "Viajes con opciones cómodas para toda la familia."));
            }
            var playa = tipoRepository.findAll().stream().filter(t -> t.getNombre().equals("Playa")).findFirst().orElseThrow();
            var urbano = tipoRepository.findAll().stream().filter(t -> t.getNombre().equals("Urbano")).findFirst().orElseThrow();
            var cultural = tipoRepository.findAll().stream().filter(t -> t.getNombre().equals("Cultural")).findFirst().orElseThrow();
            hotelRepository.findAll().forEach(h -> {
                String ubicacion = h.getUbicacion() == null ? "" : h.getUbicacion().toLowerCase();
                if (ubicacion.contains("playa") || ubicacion.contains("mar") || ubicacion.contains("alicante") || ubicacion.contains("palma")) h.getTiposDescanso().add(playa);
                if (ubicacion.contains("madrid") || ubicacion.contains("viena") || ubicacion.contains("nueva york")) h.getTiposDescanso().add(urbano);
                if (h.getTiposDescanso().isEmpty()) h.getTiposDescanso().add(cultural);
                hotelRepository.save(h);
            });
            ofertaRepository.findAll().forEach(o -> {
                o.getTiposDescanso().add(o.getDestino() != null && o.getDestino().equalsIgnoreCase("Roma") ? cultural : playa);
                ofertaRepository.save(o);
            });
            if (initializeHotels) {
                var hotels = hotelRepository.findAll().stream().sorted(Comparator.comparing(Hotel::getId)).toList();
                for (int i = 0; i < hotels.size(); i++) {
                    hotels.get(i).setFechaPublicacion(LocalDate.of(2026, 11, 30).minusDays(i * 3L));
                }
                hotelRepository.saveAll(hotels);
            }
            if (initializeFlights) {
                var flights = vueloRepository.findAll().stream().sorted(Comparator.comparing(Vuelo::getId)).toList();
                for (int i = 0; i < flights.size(); i++) {
                    flights.get(i).setFechaPublicacion(LocalDate.of(2026, 11, 29).minusDays(i * 5L));
                }
                vueloRepository.saveAll(flights);
            }
            if (initializeOffers) {
                var offers = ofertaRepository.findAll().stream().sorted(Comparator.comparing(Oferta::getId)).toList();
                for (int i = 0; i < offers.size(); i++) {
                    offers.get(i).setFechaPublicacion(LocalDate.of(2026, 11, 28).minusDays(i * 7L));
                }
                ofertaRepository.saveAll(offers);
            }
        };
    }
}

