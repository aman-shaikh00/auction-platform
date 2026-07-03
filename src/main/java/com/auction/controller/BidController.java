package com.auction.controller;

import com.auction.dto.BidRequest;
import com.auction.entity.Bid;
import com.auction.service.BidService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bids")
@RequiredArgsConstructor
public class BidController {

    private final BidService bidService;

    @PostMapping
    public Bid placeBid(
            @RequestBody BidRequest request){

        return bidService.placeBid(request);

    }

    @GetMapping("/{auctionId}")
    public List<Bid> history(
            @PathVariable Long auctionId){

        return bidService.history(auctionId);

    }

}