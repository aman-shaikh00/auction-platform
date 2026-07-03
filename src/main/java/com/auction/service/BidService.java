package com.auction.service;

import com.auction.dto.BidRequest;
import com.auction.entity.*;
import com.auction.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BidService {

    private final BidRepository bidRepository;
    private final UserRepository userRepository;
    private final AuctionRepository auctionRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Transactional
    public synchronized Bid placeBid(BidRequest request){

        User user =
                userRepository.findById(
                                request.getUserId())
                        .orElseThrow();

        Auction auction =
                auctionRepository.findById(
                                request.getAuctionId())
                        .orElseThrow();

        if(auction.getStatus()!=AuctionStatus.LIVE){

            throw new RuntimeException(
                    "Auction is not LIVE");

        }

        if(request.getAmount()
                .compareTo(
                        auction.getCurrentPrice())<=0){

            throw new RuntimeException(
                    "Bid must be higher than current price");

        }

        Bid bid = Bid.builder()
                .user(user)
                .auction(auction)
                .amount(request.getAmount())
                .bidTime(LocalDateTime.now())
                .build();

        auction.setCurrentPrice(request.getAmount());

        auction.setWinner(user);

        auctionRepository.save(auction);

        Bid savedBid = bidRepository.save(bid);

        messagingTemplate.convertAndSend(
                "/topic/auction/" + auction.getId(),
                savedBid);

        return savedBid;

    }

    public List<Bid> history(Long auctionId){

        return bidRepository.findByAuctionId(
                auctionId);

    }

}