package com.ndongoel.testsecurity.controller;

import com.ndongoel.testsecurity.entity.AccessToken;
import com.ndongoel.testsecurity.entity.MyUser;
import com.ndongoel.testsecurity.service.AccessTokenService;
import com.ndongoel.testsecurity.service.MyUserServiceDetail;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;

@RestController
public class TestController {
    private final AccessTokenService accessTokenService;
    private final MyUserServiceDetail myUserServiceDetail;

    public TestController(AccessTokenService accessTokenService, MyUserServiceDetail myUserServiceDetail) {
        this.accessTokenService = accessTokenService;
        this.myUserServiceDetail = myUserServiceDetail;
    }

    @PostMapping("/token")
    ResponseEntity<?> getAccessToken(@RequestBody MyUser myUser) {
        try {
            return ResponseEntity.ok(this.accessTokenService.generateToken(myUser));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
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