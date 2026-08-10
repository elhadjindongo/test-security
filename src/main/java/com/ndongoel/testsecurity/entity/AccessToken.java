package com.ndongoel.testsecurity.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDateTime;

/**
 * First, let's think about what data a single-use token with a limited time-to-live (TTL) should store?
 * It's supposed to be a bearer token that doesn't contain any user information. It should have a unique value for identification and an expiration time.
 */
@Entity
public class AccessToken {
    @Id
    @GeneratedValue
    private Long id;

    @Column(unique = true)
    private String token;

    private LocalDateTime issuedAt;
    private LocalDateTime expiresAt;


    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public LocalDateTime getIssuedAt() {
        return issuedAt;
    }

    public void setIssuedAt(LocalDateTime issuedAt) {
        this.issuedAt = issuedAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }
}
