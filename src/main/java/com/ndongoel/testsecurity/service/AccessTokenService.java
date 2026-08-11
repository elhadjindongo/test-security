package com.ndongoel.testsecurity.service;

import com.ndongoel.testsecurity.entity.AccessToken;
import com.ndongoel.testsecurity.entity.MyUser;
import com.ndongoel.testsecurity.repository.AccessTokenRepository;
import org.springframework.security.crypto.keygen.KeyGenerators;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class AccessTokenService {

    private final AccessTokenRepository repository;
    private final MyUserServiceDetail myUserServiceDetail;


    public AccessToken saveAccessToken(AccessToken accessToken) {
        return this.repository.save(accessToken);
    }

    public Optional<AccessToken> getByToken(String token) {
        return this.repository.findByToken(token);
    }

    public AccessToken generateToken(MyUser myUser) {
        //check if the user exist better you have to authenticate it
//        this.myUserServiceDetail.loadUserByUsername(myUser.getUsername());

        var bytes = KeyGenerators.secureRandom(10).generateKey();
        var hexString = new BigInteger(1, bytes).toString(16);

        var accessToken = new AccessToken();
        accessToken.setToken(hexString);
        accessToken.setExpiresAt(LocalDateTime.now().plusSeconds(30));// TTL = 30 seconds
        return repository.save(accessToken);
    }

    public AccessTokenService(AccessTokenRepository accessTokenRepository, MyUserServiceDetail myUserServiceDetail) {
        this.repository = accessTokenRepository;
        this.myUserServiceDetail = myUserServiceDetail;
    }


    public void deleteById(Long id) {
        this.repository.deleteById(id);
    }
}
