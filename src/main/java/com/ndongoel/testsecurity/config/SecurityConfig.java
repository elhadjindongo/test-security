package com.ndongoel.testsecurity.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {


    @Bean
    /**
     * Without a password encoder app throws java.lang.IllegalArgumentException: There is no PasswordEncoder mapped for the id "null"
     * So it's mandatory to define one even PasswordEncoderFactories.createDelegatingPasswordEncoder();
     */
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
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
                    auth.requestMatchers("/admin/**").hasAuthority("ADMIN")
                            .requestMatchers("/h2-console/**").hasAuthority("ADMIN")
                            .requestMatchers(HttpMethod.POST, "/test").hasAuthority("WRITE")
                            .requestMatchers("/user/**").hasAuthority("USER")
                            .requestMatchers(HttpMethod.GET, "/*").permitAll()
                            .requestMatchers(HttpMethod.POST, "/register").permitAll()
                            .anyRequest().denyAll();
                }) //if not .authorizeHttpRequests() all endpoint is accessible
                .httpBasic(Customizer.withDefaults()) // if not config is overridden and there is no auth method and httpBasic is for testing stateless & is not ui customizable & Sent in the Authorization header with every request as a Base64-encoded string and formlogin is statefull & Submitted via an HTTP POST
                .csrf(AbstractHttpConfigurer::disable).headers(cfg -> cfg.frameOptions(HeadersConfigurer.FrameOptionsConfig::disable))// otherwise post request is rejected via postman, swagger or angular etc. and h2-console not working
                .build();
    }
}
