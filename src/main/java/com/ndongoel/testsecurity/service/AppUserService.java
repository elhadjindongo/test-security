package com.ndongoel.testsecurity.service;

import com.ndongoel.testsecurity.adapter.AppUserAdapter;
import com.ndongoel.testsecurity.AppUserRepository;
import com.ndongoel.testsecurity.controller.Register;
import com.ndongoel.testsecurity.entity.AppUser;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AppUserService implements UserDetailsService {
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var appUser = this.appUserRepository.findByUsername(username).orElseThrow(()-> new RuntimeException("username not found"));
        return new AppUserAdapter(appUser);
    }

    public AppUser register(Register register) {
        AppUser appUser = new AppUser();
        appUser.setUsername(register.username());
        appUser.setPassword(this.passwordEncoder.encode(register.password()));
        appUser.setAuthorities(register.authorities());
        return this.appUserRepository.save(appUser);
    }

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public AppUserService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

}
