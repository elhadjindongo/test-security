package com.ndongoel.testsecurity.repository;


import com.ndongoel.testsecurity.entity.AccessToken;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface AccessTokenRepository extends CrudRepository<AccessToken, String> {
    Optional<AccessToken> findByToken(String token);
}
