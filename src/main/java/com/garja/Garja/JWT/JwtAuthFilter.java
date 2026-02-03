package com.garja.Garja.JWT;

import java.io.IOException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.garja.Garja.Service.UserDetailsServiceImpl;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthFilter extends OncePerRequestFilter{

	private static final Logger logger = LoggerFactory.getLogger(JwtAuthFilter.class);

	@Autowired
	private JwtUtils jwtUtils;
	
	@Autowired
	private UserDetailsServiceImpl userDetailsServiceImpl;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		final String authHeader = request.getHeader("Authorization");
		final String  jwtToken;
		final String email;
		
		// Skip JWT processing for OAuth2 endpoints and public endpoints
		String requestPath = request.getRequestURI();
		if(requestPath.startsWith("/oauth2/") || requestPath.startsWith("/auth/") || requestPath.startsWith("/public/")) {
			filterChain.doFilter(request, response);
			return;
		}
		
		if(authHeader ==null || authHeader.isBlank() || !authHeader.startsWith("Bearer ")) {
			filterChain.doFilter(request, response);
			return;
		}
		
		try {
			jwtToken = authHeader.substring(7);
			logger.info("Processing JWT token: " + jwtToken.substring(0, Math.min(20, jwtToken.length())) + "...");
			email = jwtUtils.extractUsername(jwtToken);
			logger.info("Extracted email from JWT: " + email);
			
			if(email!=null && SecurityContextHolder.getContext().getAuthentication()==null) {
				UserDetails userDetails = userDetailsServiceImpl.loadUserByUsername(email);
				logger.info("Loaded user details for: " + userDetails.getUsername());
				
				if(jwtUtils.isTokenValid(jwtToken, userDetails)) {
					logger.info("JWT token is valid, setting authentication");
					SecurityContext securityContext =SecurityContextHolder.createEmptyContext();
					UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(userDetails,null,userDetails.getAuthorities());
					token.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
					securityContext.setAuthentication(token);
					SecurityContextHolder.setContext(securityContext);
				} else {
					logger.warn("JWT token validation failed for user: " + email);
				}
			}
		} catch (Exception e) {
			// Log the error but don't stop the filter chain
			logger.error("JWT processing error: " + e.getMessage(), e);
			// Don't set authentication, continue without it
		}
		
		filterChain.doFilter(request,response);
	}
}
