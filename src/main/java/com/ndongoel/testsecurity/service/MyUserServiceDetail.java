package com.ndongoel.testsecurity.service;

import com.ndongoel.testsecurity.adapter.myUserAdapter;
import com.ndongoel.testsecurity.entity.MyUser;
import com.ndongoel.testsecurity.repository.MyUserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class MyUserServiceDetail implements UserDetailsService {
    private final MyUserRepository repository;

    public MyUserServiceDetail(MyUserRepository repository) {
        this.repository = repository;
    }


    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        var myUser = this.repository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found !"));

        return new myUserAdapter(myUser);
    }


    public MyUser signup(MyUser myUser) {
        return this.repository.save(myUser);
    }
}
