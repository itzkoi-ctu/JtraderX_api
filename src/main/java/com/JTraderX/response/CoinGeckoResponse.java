package com.JTraderX.response;

import lombok.Data;

import java.util.Map;

@Data
public class CoinGeckoResponse {
    private String id;
    private String symbol;
    private String name;
    private Image image;
    private MarketData market_data;

    @Data
    public static class Image {
        private String large;
    }

    @Data
    public static class MarketData {
        private Map<String, Double> current_price;
        private Map<String, Double> market_cap;
        private Map<String, Double> total_volume;
        private Map<String, Double> high_24h;
        private Map<String, Double> low_24h;

        private Double price_change_24h;
        private Double price_change_percentage_24h;
        private Double market_cap_change_24h;
        private Double market_cap_change_percentage_24h;
        private Double circulating_supply;
        private Double total_supply;
        private Integer market_cap_rank;
    }
}
