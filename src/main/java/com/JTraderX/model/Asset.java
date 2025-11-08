package com.JTraderX.model;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class Asset {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private double buyPrice;

    private double quantity;

    @ManyToOne
    private Coin coin;

    @JsonIgnore
    @ManyToOne
    private User user;

}
