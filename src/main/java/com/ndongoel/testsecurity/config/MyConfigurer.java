package com.ndongoel.testsecurity.config;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Our AccessTokenFilter needs an AuthenticationManager object.
 * However, we can't simply inject it as a bean or access it during the SecurityFilterChain building.
 * There's still a way to obtain the AuthenticationManager, but it will require some additional steps.
 * We will need to create a custom configurer class that extends AbstractHttpConfigurer and then apply it to the HttpSecurity builder.
 * In the MyConfigurer class, we override one of the AbstractHttpConfigurer methods to get the AuthenticationManager instance,
 * inject it into our AccessTokenFilter, and insert the filter into the filter chain after the UsernamePasswordAuthenticationFilter.
 * This method allows us to gain a configured AuthenticationManager object.
 * <p>
 * The specific placement of a new security filter in the security filter chain is significant if you wish to accomplish certain behaviors of multiple authentication filters, like in our case.
 * Regardless, any authentication filter must be before the AuthorizationFilter because authorization should always follow successful authentication.
 * In addition to addFilterAfter, you can use addFilter, addFilterBefore and addFilterAt methods, depending on where you want to inject the new filter.
 */
public class MyConfigurer extends AbstractHttpConfigurer<MyConfigurer, HttpSecurity> {

    @Override
    public void configure(HttpSecurity builder) {
        AuthenticationManager manager = builder.getSharedObject(AuthenticationManager.class);
        builder.addFilterBefore(new AccessTokenFilter(manager), UsernamePasswordAuthenticationFilter.class); // addBefore is recommended for token/header based as later if we add formLogin the chain is compatible and smooth as token will run before formLogin meaning our token auth is not shadowed
    }

}
