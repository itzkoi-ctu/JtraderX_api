package com.JTraderX.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping
    public String home() {
        return "Welcome to Trading Platform";
    }

    @GetMapping("/api/v1")
    public String secure(){
        return "Welcome to trading platform Secure";
    }
}
