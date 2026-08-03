package com.ndongoel.testsecurity;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestingController {

    @GetMapping("/")
    String publicAccess(){
        return "public";
    }
    @GetMapping("/admin")
    String adminAccess(){
        return "public";
    }
    @GetMapping("/user")
    String userAccess(){
        return "public";
    }
    @PostMapping("/test")
    String restrictAccess(@RequestBody String name){
        return "Hello "+name;
    }
}
