package com.dsai.travelflux.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {
    @GetMapping("/")
    public String home() { return "forward:/index.html"; }

    @GetMapping({"/hoteles", "/vuelos", "/ofertas", "/admin", "/hotel/{id}", "/vuelo/{id}", "/oferta/{id}"})
    public String spa() { return "forward:/index.html"; }
}
