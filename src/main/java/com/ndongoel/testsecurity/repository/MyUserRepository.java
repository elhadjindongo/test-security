package com.ndongoel.testsecurity.repository;

import com.ndongoel.testsecurity.entity.MyUser;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface MyUserRepository extends CrudRepository<MyUser,Long> {
    Optional<MyUser> findByUsername(String username);
}
