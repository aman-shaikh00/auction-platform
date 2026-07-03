package com.auction.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AuctionRequest {

    private String title;

    private String description;

    private BigDecimal startingPrice;

}