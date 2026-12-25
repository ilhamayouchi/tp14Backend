package com.example.lab3.controller;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Simulation d'incident (TP observabilité), active seulement si app.demo.enabled=true. */
@RestController
@RequestMapping("/api/demo")
@ConditionalOnProperty(name = "app.demo.enabled", havingValue = "true")
public class DemoController {

    @GetMapping("/error")
    public int error() {
        String value = null;
        return value.length(); // NullPointerException volontaire
    }
}
