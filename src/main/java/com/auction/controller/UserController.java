package com.auction.controller;

import com.auction.dto.UserRequest;
import com.auction.entity.User;
import com.auction.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public User createUser(
            @RequestBody UserRequest request){

        return userService.create(request);

    }

    @GetMapping
    public List<User> getUsers(){

        return userService.getAll();

    }

}