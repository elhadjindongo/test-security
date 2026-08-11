package com.ndongoel.testsecurity.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatchers;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Our filter will extend the OncePerRequestFilter abstract class to ensure it's called exactly once for each request.
 * We'll apply this filter only to a single endpoint and if authentication fails, we'll reject the request immediately and return an error message to the client.
 * The request filtering logic will be inside the doFilterInternal method, provided by the parent class, which we need to override. The logic will be as follows:
 * If the request is "/" request except "/token" and "/signup", try to authenticate it, otherwise, pass it to the next filter in the chain.
 * If the request has the Access-Token header, extract the token from it. Otherwise, throw a BadCredentialsException.
 * Create a non-authenticated Authentication object and put the token inside it.
 * Pass the Authentication object to the AuthenticationManager and receive back an authenticated Authentication object.
 * If an AuthenticationException is thrown during the authentication process, catch it and invoke the AuthenticationEntryPoint to send an error response to the client.
 * Place the authenticated Authentication object in the SecurityContext and pass the request to the next filter in the chain.
 */
//Right now new AccessTokenFilter(manager) bypasses DI, which is fine for a single dependency but gets awkward as AccessTokenFilter grows (logging, metrics, config properties, etc.). Consider:
public class AccessTokenFilter extends OncePerRequestFilter {

    //   match all path excepts /token and /signup
    private final RequestMatcher matcher = RequestMatchers.allOf(
            RequestMatchers.not(PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/token")),
            RequestMatchers.not(PathPatternRequestMatcher.withDefaults().matcher(HttpMethod.POST, "/signup"))
    );

    private final AuthenticationEntryPoint authenticationEntryPoint = (_, response, exception) -> {
       //defensive hardening - it's good practice to guard entry point against a rare double write
        if (response.isCommitted()) {
            return;
        }
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.getWriter().write(exception.getMessage());
    };

    private final AuthenticationManager authenticationManager;

    public AccessTokenFilter(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    /**
     * For matching requests, it fetches the Access-Token header value, creates an Authentication object,
     * and tries to authenticate it via the AuthenticationManager. The authenticated Authentication object is then put into the SecurityContext
     * and the request is passed to the next filter in the chain.
     * If authentication fails, the filter invokes the AuthenticationEntryPoint logic and breaks the chain.
     */
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain filterChain) throws ServletException, IOException {
        //we filter only for requests that are not /token and /signup on post method
        if (this.matcher.matches(request)) {
            try {
                //getting the token
                String token = request.getHeader("Access-Token");
                if (token != null) {
                    Authentication authentication = new AccesTokenAuthentication(token);
                    authentication = this.authenticationManager.authenticate(authentication); //authenticate with the token
                    SecurityContextHolder.getContext().setAuthentication(authentication); //save the authenticated user in the security context
                    //process next filter
                    filterChain.doFilter(request, response);
                    return;
                }
                throw new BadCredentialsException("Access token is missing !");

            } catch (AuthenticationException ex) {
                this.authenticationEntryPoint.commence(request, response, ex);
                return;
            }
        }
        filterChain.doFilter(request, response); // proceed to next filter
    }
}
