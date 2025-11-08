package com.JTraderX.controller;


import com.JTraderX.model.Coin;
import com.JTraderX.services.coin.CoinService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("${api.prefix}/coins")
public class CoinController {

    @Autowired
    private CoinService coinService;

    @Autowired
    private ObjectMapper objectMapper;

    @GetMapping("/coin")
    ResponseEntity<List<Coin>>getCoinList(
            @RequestParam(required = false, name = "page", defaultValue = "0") int page,
            @RequestParam(required = false, name = "size", defaultValue = "10") int size

    ) throws Exception{
        List<Coin> coinList = coinService.getCoinList(page,size);

        return new ResponseEntity<>(coinList, HttpStatus.ACCEPTED) ;
    }

    @GetMapping("/{coinId}/chart")
    ResponseEntity<JsonNode>getMarketChart(@PathVariable String coinId,
                                             @RequestParam("days") int days
                                             ) throws Exception{
        String response = coinService.getMarketChart(coinId, days);
        JsonNode jsonNode = objectMapper.readTree(response);


        return new ResponseEntity<>(jsonNode, HttpStatus.ACCEPTED) ;
    }

    @GetMapping("/search")
    ResponseEntity<JsonNode> searchCoin(@RequestParam("q") String keyword) throws JsonProcessingException {
        String coin = null;
        try {
            coin = coinService.searchCoin(keyword);
            JsonNode jsonNode = objectMapper.readTree(coin);
            return ResponseEntity.ok(jsonNode);

        }
        catch (JsonProcessingException e) {
            // Handle JSON parsing errors
            System.out.println("Failed to parse the searched trading coin data: " + e.getMessage());

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .header("X-Error-Type", "JSON_PARSING")
                    .header("X-Error-Message", "Failed to parse the searched trading coin data!")
                    .body(null);
        }
        catch (Exception e) {

            System.out.println("Failed to search for coin: " + e.getMessage());

            // Return error response
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .header("X-Error-Type", "SEARCH_ERROR")
                    .header("X-Error-Message", "Failed to search for coin data!")
                    .body(null);
        }
    }

    @GetMapping("/top50")
    ResponseEntity<JsonNode> getTop50CoinsByMarketCapRank() throws JsonProcessingException {
        try {
            String coin = coinService.getTop50CoinsByMarketCapRank();
            JsonNode jsonNode = objectMapper.readTree(coin);

            return ResponseEntity.ok(jsonNode);
        }
        catch (JsonProcessingException e) {
            // Handle JSON parsing errors
            System.out.println("Failed to parse 50 coins rank data: " + e.getMessage());

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .header("X-Error-Type", "JSON_PARSING")
                    .header("X-Error-Message", "Failed to parse 50 coins rank data!")
                    .body(null);
        }
        catch (Exception e) {

            System.out.println("Failed to get 50 top coins by market rank: " + e.getMessage());

            // Return error response
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .header("X-Error-Type", "SEARCH_ERROR")
                    .header("X-Error-Message", "Failed to get 50 top coins by market rank data!")
                    .body(null);
        }
    }

    @GetMapping("/trending")
    ResponseEntity<JsonNode> getTrendingCoin() throws JsonProcessingException {
        try {
            String coin = coinService.getTrendingCoins();
            JsonNode jsonNode = objectMapper.readTree(coin);
            return ResponseEntity.ok(jsonNode);
        }
        catch (JsonProcessingException e) {
            // Handle JSON parsing errors
            System.out.println("Failed to parse trading coin data: " + e.getMessage());

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .header("X-Error-Type", "JSON_PARSING")
                    .header("X-Error-Message", "Failed to parse trading coin data!")
                    .body(null);
        }
        catch (Exception e) {
            // Handle all other errors
            System.out.println("Failed to retrieve trading coin data: " + e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .header("X-Error-Type", "SERVICE_ERROR")
                    .header("X-Error-Message", "Failed to retrieve trading coin data!")
                    .body(null);
        }

    }

    @GetMapping("/details/{coinId}")
    public ResponseEntity<JsonNode> getCoinDetails(@PathVariable String coinId) throws Exception {
        String coin = coinService.getCoinDetails(coinId); // Nếu lỗi → throw lên
        JsonNode jsonNode = objectMapper.readTree(coin);  // Nếu lỗi → throw JsonProcessingException

        return ResponseEntity.ok(jsonNode);
    }


}
