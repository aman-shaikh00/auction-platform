package com.auction.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BidRequest {

    private Long userId;

    private Long auctionId;

    private BigDecimal amount;

}