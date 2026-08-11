package com.ndongoel.testsecurity.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private final AccessTokenAuthenticationProvider accessTokenAuthenticationProvider; //inject our custom provider

    public SecurityConfig(AccessTokenAuthenticationProvider accessTokenAuthenticationProvider) {
        this.accessTokenAuthenticationProvider = accessTokenAuthenticationProvider;
    }
    /*
    to perform auth for user that want to get a token
     */
    @Bean
    public AuthenticationManager authenticationManager(HttpSecurity http,
                                                       DaoAuthenticationProvider daoAuthenticationProvider,
                                                       AccessTokenAuthenticationProvider accessTokenAuthenticationProvider) throws Exception {

        AuthenticationManagerBuilder authBuilder = http.getSharedObject(AuthenticationManagerBuilder.class);
        authBuilder.authenticationProvider(daoAuthenticationProvider);
        authBuilder.authenticationProvider(accessTokenAuthenticationProvider);
        return authBuilder.build();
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
        //inject our custom manager
        MyConfigurer myConfigurer = new MyConfigurer();
        http.apply(myConfigurer);
        //as there is not many filterChain we can keep the code concise and get rid of MyConfigurer otherwise the above is recommended approach
//        http.getSharedObject(AuthenticationManagerBuilder.class)
//                .authenticationProvider(accessTokenAuthenticationProvider)
//                .build();
        return http
                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers(HttpMethod.POST, "/signup", "/token").permitAll()
                            .anyRequest().authenticated();
                }) //if not .authorizeHttpRequests() all endpoint is accessible
//                .httpBasic(Customizer.withDefaults()) // if not config is overridden and there is no auth method and httpBasic is for testing stateless & is not ui customizable & Sent in the Authorization header with every request as a Base64-encoded string and formlogin is statefull & Submitted via an HTTP POST
                .authenticationProvider(this.accessTokenAuthenticationProvider)
                .csrf(AbstractHttpConfigurer::disable) // otherwise post request is rejected via postman, swagger or angular etc.
                .build();
    }
}
