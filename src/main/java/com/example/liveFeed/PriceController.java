package com.example.liveFeed;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class PriceController {

    @Autowired
    private MarketDataService marketDataService;

    @PostMapping("/subscribe")
    public void subscribe(@RequestBody String symbol) {
        marketDataService.subscribe(symbol);
    }

    @GetMapping("/health")
    public String healthCheck() {
        return "Controller is working!";
    }
}