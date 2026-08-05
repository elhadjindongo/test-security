package com.ndongoel.testsecurity.controller;


import com.ndongoel.testsecurity.service.AppUserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

@RestController
public class TestingController {
    private final AppUserService appUserService;

    public TestingController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }


    @GetMapping("/")
    String publicAccess(){
        return "public";
    }
    @GetMapping("/admin")
    String adminAccess(){
        return "admin";
    }
    @GetMapping("/user")
    String userAccess(){
        return "user";
    }
    @PostMapping("/test")
    String restrictAccess(@RequestBody String name){
        return "Hello "+name;
    }

    @PostMapping("/register")
    String restrictAccess(@RequestBody Register register){
        this.appUserService.register(register);
        return "Registration success !";
    }

}


