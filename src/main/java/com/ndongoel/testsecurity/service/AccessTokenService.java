package com.ndongoel.testsecurity.service;

import com.ndongoel.testsecurity.entity.AccessToken;
import com.ndongoel.testsecurity.entity.MyUser;
import com.ndongoel.testsecurity.repository.AccessTokenRepository;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Service;

@Service
public class AccessTokenService {

    private final AccessTokenRepository repository;
    private final MyUserServiceDetail myUserServiceDetail;


    public AccessToken saveAccessToken(AccessToken accessToken) {
        return this.repository.save(accessToken);
    }

    public AccessToken getByToken(String token) {
        return this.repository.findByToken(token).orElseThrow(() -> new RuntimeException("token not found !"));
    }
    public AccessToken generateToken(MyUser myUser) {
        //todo to be implmented
        return null;
    }

    public AccessTokenService(AccessTokenRepository accessTokenRepository, MyUserServiceDetail myUserServiceDetail) {
        this.repository = accessTokenRepository;
        this.myUserServiceDetail = myUserServiceDetail;
    }


}
