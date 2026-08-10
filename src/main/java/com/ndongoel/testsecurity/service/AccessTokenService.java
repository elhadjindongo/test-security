package com.ndongoel.testsecurity.service;

import com.ndongoel.testsecurity.entity.AccessToken;
import com.ndongoel.testsecurity.repository.AccessTokenRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Service;

@Service
public class AccessTokenService {

    private final AccessTokenRepository repository;


    public AccessToken saveAccessToken(AccessToken accessToken) {
        return this.repository.save(accessToken);
    }

    public AccessToken getByToken(String token) {
        return this.repository.findByToken(token).orElseThrow(() -> new RuntimeException("token not found !"));
    }


    public AccessTokenService(AccessTokenRepository accessTokenRepository) {
        this.repository = accessTokenRepository;
    }
}
