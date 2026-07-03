package com.auction.controller;

import com.auction.dto.AuctionRequest;
import com.auction.entity.Auction;
import com.auction.service.AuctionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auctions")
@RequiredArgsConstructor
public class AuctionController {

    private final AuctionService auctionService;

    @PostMapping
    public Auction createAuction(
            @RequestBody AuctionRequest request){

        return auctionService.create(request);

    }

    @PutMapping("/{id}/start")
    public Auction startAuction(
            @PathVariable Long id){

        return auctionService.start(id);

    }

    @PutMapping("/{id}/end")
    public Auction endAuction(
            @PathVariable Long id){

        return auctionService.end(id);

    }

    @GetMapping
    public List<Auction> getAuctions(){

        return auctionService.getAll();

    }

}