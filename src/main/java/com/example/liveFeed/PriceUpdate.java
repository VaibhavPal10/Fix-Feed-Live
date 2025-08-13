package com.example.liveFeed;

import lombok.Data;

@Data
public class PriceUpdate { // <-- This name must exactly match the filename
    private String symbol;
    private double price;
}