package com.dsai.travelflux;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TravelFluxApplicationTests {

    @Autowired
    private MockMvc mockMvc;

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
}
