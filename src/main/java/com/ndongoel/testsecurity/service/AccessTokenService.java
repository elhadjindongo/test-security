package com.ndongoel.testsecurity.service;

import com.ndongoel.testsecurity.entity.AccessToken;
import com.ndongoel.testsecurity.entity.MyUser;
import com.ndongoel.testsecurity.repository.AccessTokenRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.keygen.KeyGenerators;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class AccessTokenService {

    private final AccessTokenRepository repository;
    private final DaoAuthenticationProvider daoAuthenticationProvider;


    public Optional<AccessToken> getByToken(String token) {
        return this.repository.findByToken(token);
    }

    public AccessToken generateToken(MyUser myUser) {
            //first authenticate the user
            Authentication authRequest = UsernamePasswordAuthenticationToken.unauthenticated(myUser.getUsername(), myUser.getPassword());
            this.daoAuthenticationProvider.authenticate(authRequest);

        var bytes = KeyGenerators.secureRandom(10).generateKey();
        var hexString = new BigInteger(1, bytes).toString(16);

        var accessToken = new AccessToken();
        accessToken.setToken(hexString);
        accessToken.setExpiresAt(LocalDateTime.now().plusSeconds(30));// TTL = 30 seconds
        return repository.save(accessToken);
    }

    public AccessTokenService(AccessTokenRepository accessTokenRepository, DaoAuthenticationProvider daoAuthenticationProvider) {
        this.repository = accessTokenRepository;
        this.daoAuthenticationProvider = daoAuthenticationProvider;
    }


    public void deleteById(Long id) {
        this.repository.deleteById(id);
    }
}
