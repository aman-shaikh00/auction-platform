package com.auction.service;

import com.auction.dto.UserRequest;
import com.auction.entity.User;
import com.auction.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository repository;

    public User create(UserRequest request){

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .build();

        return repository.save(user);

    }

    public List<User> getAll(){

        return repository.findAll();

    }

}