package com.ndongoel.testsecurity;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    /*
        Authentication is the process through which we confirm the identity of a user attempting to access our application.
        To begin with, keep in mind that authorization always takes place after authentication.
        Once a client is authenticated, the system determines whether they have permission to access the requested resource (Authorization).
        The main aim of authorization is to grant access to specific app resources to some authenticated users and restrict access to others.


        Authorities represent the actions that users can perform within your app.
        They help you control which actions are possible for a user within your app.
        For example, Jessica may only be able to make READ and WRITE requests to certain endpoints, while Joseph can make READ, WRITE, DELETE, and UPDATE requests to those endpoints.
        Internally, an authority is simply a string, and we can choose any names for authorities when developing an application.

        Roles, on the other hand, are groups of authorities.
        For instance, you may define two types of users in your application: one type may only be able to read and write data, while the other type may be able to read, write, update, and delete data.
        Instead of using four authorities, you can simply define two roles, such as ROLE_USER and ROLE_ADMIN.
        In Spring Security, roles and authorities are often used interchangeably. Behind the scenes, roles are simply authorities with the prefix "ROLE_"
        When defining roles using the roles method, you don't need to add the ROLE_ prefix because Spring Security will automatically add it.
        However, when defining a role using the authorities method, you must prefix it with ROLE_
     */
    @Bean
    /**
     * Define simple hardcoded Inmemory user
     */
    public UserDetailsService userDetailsService() {
        var user1 = User.withUsername("elhadji").password(this.passwordEncoder().encode("password")).roles("USER").build();
        var user2 = User.withUsername("max").passwordEncoder(pwd -> pwd).password("max").roles("ADMIN").build();
        //ROLE_ is auto added if we use .roles()
        //authorities is
        var user3 = User.withUsername("fatimah").password(this.passwordEncoder().encode("fatimah")).authorities("WRITE").build();
        return new InMemoryUserDetailsManager(user1, user2, user3);
    }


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
                    auth.requestMatchers("/admin/**").hasRole("ADMIN")
                            .requestMatchers(HttpMethod.POST, "/test").hasAuthority("WRITE")
                            .requestMatchers("/user/**").hasRole("USER")
                            .requestMatchers(HttpMethod.GET, "/*").permitAll()
                            .anyRequest().denyAll();
                }) //if not .authorizeHttpRequests() all endpoint is accessible
                .httpBasic(Customizer.withDefaults()) // if not config is overridden and there is no auth method and httpBasic is for testing stateless & is not ui customizable & Sent in the Authorization header with every request as a Base64-encoded string and formlogin is statefull & Submitted via an HTTP POST
                .csrf(AbstractHttpConfigurer::disable) // otherwise post request is rejected via postman, swagger or angular etc.
                .build();
    }
}
