package com.auction.service;

import com.auction.dto.AuctionRequest;
import com.auction.entity.Auction;
import com.auction.entity.AuctionStatus;
import com.auction.repository.AuctionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuctionService {

    private final AuctionRepository repository;

    public Auction create(AuctionRequest request){

        Auction auction = Auction.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .startingPrice(request.getStartingPrice())
                .currentPrice(request.getStartingPrice())
                .status(AuctionStatus.CREATED)
                .build();

        return repository.save(auction);

    }

    public Auction start(Long id){

        Auction auction =
                repository.findById(id)
                        .orElseThrow();

        auction.setStatus(AuctionStatus.LIVE);

        auction.setStartTime(LocalDateTime.now());

        return repository.save(auction);

    }

    public Auction end(Long id){

        Auction auction =
                repository.findById(id)
                        .orElseThrow();

        auction.setStatus(AuctionStatus.ENDED);

        auction.setEndTime(LocalDateTime.now());

        return repository.save(auction);

    }

    public List<Auction> getAll(){

        return repository.findAll();

    }

}