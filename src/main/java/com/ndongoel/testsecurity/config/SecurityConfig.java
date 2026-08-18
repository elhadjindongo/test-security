package com.ndongoel.testsecurity.config;

import com.ndongoel.testsecurity.service.MyUserServiceDetail;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.authentication.ott.OneTimeToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.ott.DefaultGenerateOneTimeTokenRequestResolver;
import org.springframework.security.web.authentication.ott.GenerateOneTimeTokenRequestResolver;
import org.springframework.security.web.authentication.ott.OneTimeTokenGenerationSuccessHandler;

import java.io.IOException;
import java.time.Duration;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return NoOpPasswordEncoder.getInstance(); // for the sake of testing
    }

    /*
needed to authenticate user that requests a token
 */
    @Bean
    public DaoAuthenticationProvider daoAuthenticationProvider(PasswordEncoder passwordEncoder, MyUserServiceDetail userDetailsService) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return provider;
    }

    /**
     * this allow to config the security, urls,cors, cqrs etc.
     * you can use wildcards in your endpoint path patterns to match multiple URLs. The patterns provided to request matchers support the following wildcards:
     * <p>
     * ? matches one character. For example, requestMatchers("/?") matches /a and /b but not / or /ab.
     * <p>
     * * matches zero or more characters. For example, requestMatchers("/*") matches /, /abc, and /defg but not /ab/cd.
     * <p>
     * ** matches zero or more directories in a path. For example, requestMatchers("/**") matches /, /ab, /cd, and /a/b/c.
     * You can place wildcards at any point of the path to match any possible URL
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers(HttpMethod.POST, "/signup", "/ott/**", "/login/ott").permitAll()
                            .anyRequest().authenticated();
                }) //if not .authorizeHttpRequests() all endpoint is accessible
                .oneTimeTokenLogin(ott ->
                        //implements OneTimeTokenGenerationSuccessHandler() for more customizations
                        ott
                                .tokenGenerationSuccessHandler((_, response, oneTimeToken) -> {
                                    response.setContentType("application/json");
                                    response.getWriter().write(oneTimeToken.getTokenValue());
                                })
                                .successHandler((request, response, authentication) -> {
                                            response.setContentType("application/json");
                                            response.getWriter().write("Logged in as : " + authentication.getPrincipal());
                                        }
                                )
                                .showDefaultSubmitPage(false)
                )
                .csrf(AbstractHttpConfigurer::disable) // otherwise post request is rejected via postman, swagger or angular etc.
                .build();
    }

    @Bean
    /**
     * this is to customize the expiration time of the token
     */
    public GenerateOneTimeTokenRequestResolver generateOneTimeTokenRequestResolver(){
        DefaultGenerateOneTimeTokenRequestResolver delegate = new DefaultGenerateOneTimeTokenRequestResolver();
        delegate.setExpiresIn(Duration.ofMinutes(5));
        return delegate;
    }
}
