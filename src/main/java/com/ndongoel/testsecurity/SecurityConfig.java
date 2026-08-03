package com.ndongoel.testsecurity;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
public class SecurityConfig {

    @Bean
    /**
     * Define simple hardcoded Inmemory user
     */
    public UserDetailsService userDetailsService() {
        var user1 = User.withUsername("elhadji").password(this.passwordEncoder().encode("password")).roles("USER").build();
        var user2 = User.withUsername("max").passwordEncoder(pwd -> pwd).password("max123").roles("ADMIN").build();
        //ROLE_ is auto added if we use .roles()
        //authorities is
        var user3 = User.withUsername("fatimah").password(this.passwordEncoder().encode("fatimah")).authorities("ROLE_USER").build();
        return new InMemoryUserDetailsManager(user1, user2, user3);
    }


    @Bean
    /**
     * Without a password encoder app throws java.lang.IllegalArgumentException: There is no PasswordEncoder mapped for the id "null"
     * So it's mandatory to define one.
     */
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
