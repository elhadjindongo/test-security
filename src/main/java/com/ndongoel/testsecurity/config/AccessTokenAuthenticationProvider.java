package com.ndongoel.testsecurity.config;

import com.ndongoel.testsecurity.service.AccessTokenService;
import jakarta.transaction.Transactional;
import org.jspecify.annotations.NonNull;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Objects;

@Component
public class AccessTokenAuthenticationProvider implements AuthenticationProvider {
    private final AccessTokenService accessTokenService;

    public AccessTokenAuthenticationProvider(AccessTokenService accessTokenService) {
        this.accessTokenService = accessTokenService;
    }


    @Transactional(rollbackOn = BadCredentialsException.class)
    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String token = Objects.requireNonNull(authentication.getCredentials()).toString();
        var accessToken = this.accessTokenService.getByToken(token).orElseThrow(() -> new BadCredentialsException("Bad credentials: Token invalid !"));
        if (LocalDateTime.now().isAfter(accessToken.getExpiresAt())) {
            throw new BadCredentialsException("Token expired !");
        }
        //it's a one time token so delete it
        this.accessTokenService.deleteById(accessToken.getId());
        authentication.setAuthenticated(true);
        return authentication;
    }

    /**
     *  AuthenticationManager will call this AuthenticationProvider only for AccessTokenAuthentication objects and not for any other Authentication implementations.
     * @param authentication the authentication object
     * @return true if the provided class is AccessTokenAuthentication and false otherwise.
     */
    @Override
    public boolean supports(@NonNull Class<?> authentication) {
        return AccesTokenAuthentication.class.equals(authentication);
    }
}
