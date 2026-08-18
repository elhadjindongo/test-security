package com.ndongoel.testsecurity.controller;

import com.ndongoel.testsecurity.entity.MyUser;
import com.ndongoel.testsecurity.service.MyUserServiceDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

@RestController
public class TestController {
    private final MyUserServiceDetail myUserServiceDetail;

    public TestController( MyUserServiceDetail myUserServiceDetail) {
        this.myUserServiceDetail = myUserServiceDetail;
    }


    @GetMapping("/")
    ResponseEntity<String> securedPage() {
        var token = Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getCredentials();
        return ResponseEntity.ok("you have access ! token = " + token);

    }

    @PostMapping("/signup")
    MyUser signup(@RequestBody MyUser myUser) {
        return this.myUserServiceDetail.signup(myUser);
    }
}