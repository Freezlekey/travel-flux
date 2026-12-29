package com.dsai.travelflux;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockMultipartFile;
import com.dsai.travelflux.service.ImageStorageService;
import java.nio.file.Files;
import java.nio.file.Path;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.transaction.annotation.Transactional;
import com.dsai.travelflux.model.Hotel;
import com.dsai.travelflux.model.Oferta;
import com.dsai.travelflux.model.Vuelo;
import com.dsai.travelflux.repository.HotelRepository;
import com.dsai.travelflux.repository.OfertaRepository;
import com.dsai.travelflux.repository.VueloRepository;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@SpringBootTest
@AutoConfigureMockMvc
class TravelFluxApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired private HotelRepository hotelRepository;
    @Autowired private VueloRepository vueloRepository;
    @Autowired private OfertaRepository ofertaRepository;
    @Autowired private ImageStorageService imageStorage;

    @Test
    void contextLoads() {
    }

    @Test
    void fullCatalogEndpointsReturnAllSeededHotelsAndFlights() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();
        String hoteles = mockMvc.perform(get("/api/hoteles"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String vuelos = mockMvc.perform(get("/api/vuelos"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        Assertions.assertEquals(8, objectMapper.readTree(hoteles).size());
        Assertions.assertEquals(4, objectMapper.readTree(vuelos).size());
    }

    @Test
    void hotelCreationRejectsNonImageBeforeSavingDatabaseRecord() throws Exception {
        long countBefore = hotelRepository.count();
        MockMultipartFile data = new MockMultipartFile("datos", "", "application/json", "{\"nombre\":\"Invalid image test\",\"ubicacion\":\"Madrid\",\"estrellas\":3,\"descripcion\":\"Description\",\"historia\":\"History\",\"popularidad\":\"Popular\",\"urlOficial\":\"\",\"tiposDescansoIds\":[]}".getBytes());
        MockMultipartFile image = new MockMultipartFile("imagen", "not-image.jpg", "image/jpeg", "not an image".getBytes());

        mockMvc.perform(multipart("/api/hoteles").file(data).file(image))
                .andExpect(status().isBadRequest());

        Assertions.assertEquals(countBefore, hotelRepository.count());
    }

    @Test
    void seededCatalogEntriesHaveDistinctPublicationDates() {
        Assertions.assertEquals(8, hotelRepository.findAll().stream().map(Hotel::getFechaPublicacion).distinct().count());
        Assertions.assertEquals(4, vueloRepository.findAll().stream().map(Vuelo::getFechaPublicacion).distinct().count());
    }

    @Test
    @Transactional
    void hotelCanStoreLongOfficialBookingUrl() {
        String officialUrl = "https://www.booking.com/hotel/es/" + "hampton-by-hilton-alicante-airport-".repeat(15);
        Hotel hotel = new Hotel("Long URL Hotel", "Alicante", 3, "Description", "History", null, "Popular", officialUrl);

        Hotel saved = hotelRepository.saveAndFlush(hotel);

        Assertions.assertEquals(officialUrl, hotelRepository.findById(saved.getId()).orElseThrow().getUrlOficial());
    }

    @Test
    void tipoDescansoCanBeCreatedUpdatedAndDeletedAsJson() throws Exception {
        ObjectMapper objectMapper = new ObjectMapper();
        String created = mockMvc.perform(post("/api/tipos-descanso")
                        .contentType(APPLICATION_JSON)
                        .content("{\"nombre\":\"Test\",\"descripcion\":\"Created through API\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = objectMapper.readTree(created).get("id").asLong();

        mockMvc.perform(put("/api/tipos-descanso/" + id)
                        .contentType(APPLICATION_JSON)
                        .content("{\"nombre\":\"Updated\",\"descripcion\":\"Updated through API\"}"))
                .andExpect(status().isOk())
                .andExpect(content().json(("{\"id\":%d,\"nombre\":\"Updated\",\"descripcion\":\"Updated through API\"}").formatted(id)));

        mockMvc.perform(delete("/api/tipos-descanso/" + id)).andExpect(status().isNoContent());
    }

    @Test
    @Transactional
    void deletingHotelAlsoDeletesItsRelatedOffers() throws Exception {
        Hotel hotel = hotelRepository.save(new Hotel("Test Hotel", "Test City", 3, "Description", "History", null, "Popular", ""));
        String imageUrl = imageStorage.store(new MockMultipartFile("imagen", "test.png", "image/png", new byte[]{(byte) 0x89, 'P', 'N', 'G', 13, 10, 26, 10}), "hotel", hotel.getId());
        hotel.setImagenUrl(imageUrl);
        hotelRepository.saveAndFlush(hotel);
        Vuelo flight = vueloRepository.findAll().get(0);
        Oferta offer = ofertaRepository.save(new Oferta("Test City", 10, "2026-01-01", "2026-01-31", "Test offer", hotel, flight, null));

        mockMvc.perform(delete("/api/hoteles/" + hotel.getId())).andExpect(status().isNoContent());

        Assertions.assertFalse(hotelRepository.existsById(hotel.getId()));
        Assertions.assertFalse(ofertaRepository.existsById(offer.getId()));
        Assertions.assertFalse(Files.exists(Path.of("uploads/hotel-" + hotel.getId() + ".png")));
    }

    @Test
    @Transactional
    void deletingFlightAlsoDeletesItsRelatedOffers() throws Exception {
        Hotel hotel = hotelRepository.findAll().get(0);
        Vuelo flight = vueloRepository.save(new Vuelo("Test Origin", "Test Destination", "A", "B", "1h", "Directo", "Test Air", "TST", "DST", null));
        Oferta offer = ofertaRepository.save(new Oferta("Test Destination", 10, "2026-01-01", "2026-01-31", "Test offer", hotel, flight, null));

        mockMvc.perform(delete("/api/vuelos/" + flight.getId())).andExpect(status().isNoContent());

        Assertions.assertFalse(vueloRepository.existsById(flight.getId()));
        Assertions.assertFalse(ofertaRepository.existsById(offer.getId()));
    }
}
