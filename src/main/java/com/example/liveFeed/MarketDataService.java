package com.example.liveFeed;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

@Service
public class MarketDataService {

    @Autowired
    private FixService fixService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    private final Set<String> subscribedSymbols = new CopyOnWriteArraySet<>();
    private final RestTemplate restTemplate = new RestTemplate();
    private final String API_KEY = "d2e1t11r01qjrul5k9bgd2e1t11r01qjrul5k9c0"; // <-- IMPORTANT: Use your key

    public void subscribe(String symbol) {
        subscribedSymbols.add(symbol.toUpperCase());
        System.out.println("Subscribed to new symbol: " + symbol);
    }

    @Scheduled(fixedRate = 15000) // Runs every 15 seconds
    public void fetchDataForAllSymbols() {
        if (subscribedSymbols.isEmpty()) {
            return;
        }

        for (String symbol : subscribedSymbols) {
            try {
                String url = String.format("https://finnhub.io/api/v1/quote?symbol=%s&token=%s", symbol, API_KEY);
                var apiResponse = restTemplate.getForObject(url, java.util.Map.class);

                if (apiResponse != null && apiResponse.get("c") != null) {
                    double price = ((Number) apiResponse.get("c")).doubleValue();

                    if (price > 0) {
                        PriceUpdate priceUpdate = new PriceUpdate();
                        priceUpdate.setSymbol(symbol);
                        priceUpdate.setPrice(price);

                        String fixMessage = fixService.createFixExecutionReport(priceUpdate);
                        
                        // Send to a dynamic topic specific to the symbol
                        messagingTemplate.convertAndSend("/topic/trades/" + symbol, fixMessage);
                    }
                }
            } catch (Exception e) {
                System.err.println("Error fetching data for " + symbol + ": " + e.getMessage());
            }
        }
    }
}