package com.ndongoel.testsecurity.controller;


import com.ndongoel.testsecurity.adapter.AppUserAdapter;
import com.ndongoel.testsecurity.entity.AppUser;
import com.ndongoel.testsecurity.service.AppUserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;
import java.util.Set;

@RestController
public class TestingController {
    private final AppUserService appUserService;

    public TestingController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }


    @GetMapping("/")
    String publicAccess() {
        return "public";
    }

    @GetMapping("/admin")
    String adminAccess(@AuthenticationPrincipal AppUserAdapter appUser) { //Object must implement UserDetails
        return "admin : %s and roles : %s".formatted(appUser.getUsername(), appUser.getAuthorities());
    }

    @GetMapping("/user")
    String userAccess(Authentication authentication) {
        return "user : " + authentication.getName();
    }

    @PostMapping("/test")
    String restrictAccess(@RequestBody String name) {
        return "Hello " + name;
    }

    @PostMapping("/register")
    String restrictAccess(@RequestBody Register register) {
        this.appUserService.register(register);
        return "Registration success !";
    }

    @GetMapping("/users")
    String usersAccess(Authentication authentication) {
        AppUserAdapter app = (AppUserAdapter) authentication.getPrincipal(); //should be casted to an object that implment UserDetails
        assert app != null;
        return "user : %s roles: %s".formatted(app.getUsername(), app.getAuthorities());
    }

    @GetMapping("/users-context")
    String usersAccess() {
        AppUserAdapter app = (AppUserAdapter) Objects.requireNonNull(SecurityContextHolder.getContext().getAuthentication()).getPrincipal();
        assert app != null;
        return "user : %s roles: %s".formatted(app.getUsername(), app.getAuthorities());
    }
    /*
    you can use an Authentication object (getName() et getAuthorities()) after the authentication is completed to get details about the current user;
    an Authentication object (or Principal It's an interface that the Authentication interface extends. It has only one method, getName().) can be obtained in a method of a controller by specifying it as a method argument;
    the @AuthenticationPrincipal annotation allows injecting a UserDetails object (or its implementation) directly in a method of a controller.
    using the SecurityContextHolder you can get an Authentication object anywhere in your app;

     */
}


