package com.tabletennis.portal.security.jwt;

import com.tabletennis.portal.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import javax.crypto.SecretKey;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JwtService {

	private final JwtProperties jwtProperties;

	/**
	 * Generates a JWT access token for the given user details.
	 * @param userDetails the user details for which the access token is to be generated
	 * @return a string representing the generated JWT access token
	 */
	public String generateAccessToken(UserDetails userDetails) {
		return buildToken(new HashMap<>(), userDetails, jwtProperties.accessTokenExpirationMs());
	}

	/**
	 * Extracts the username from the provided JWT token.
	 * @param token the JWT token from which the username is to be extracted
	 * @return the username extracted from the token, or null if the token is invalid
	 */
	public String extractUsername(String token) {
		return extractClaim(token, Claims::getSubject);
	}

	/**
	 * Validates the provided JWT token against the given user details.
	 * @param token the JWT token to validate
	 * @param userDetails the user details to validate against the token
	 * @return true if the token is valid and matches the user details, false otherwise
	 */
	public boolean isTokenValid(String token, UserDetails userDetails) {
		String username = extractUsername(token);
		return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
	}

	/**
	 * Builds a JWT token containing the specified claims and user details with a defined expiration time.
	 * @param extraClaims additional claims to include in the JWT payload
	 * @param userDetails the user details to associate with the token
	 * @param expirationMs the expiration time for the token, specified in milliseconds
	 * @return a string representing the generated JWT token
	 */
	private String buildToken(Map<String, Object> extraClaims, UserDetails userDetails, long expirationMs) {
		Date now = new Date();
		return Jwts.builder()
				.claims(extraClaims)
				.subject(userDetails.getUsername())
				.issuedAt(now)
				.expiration(new Date(now.getTime() + expirationMs))
				.signWith(getSigningKey())
				.compact();
	}

	/**
	 * Checks whether the given JWT token is expired.
	 * @param token the JWT token to check for expiration
	 * @return true if the token is expired, false otherwise
	 */
	private boolean isTokenExpired(String token) {
		return extractClaim(token, Claims::getExpiration).before(new Date());
	}

	/**
	 * Extracts a specific claim from a JWT token using the provided claims resolver function.
	 * @param <T> the type of the claim to be extracted
	 * @param token the JWT token from which the claim will be extracted
	 * @param claimsResolver a function to resolve the desired claim from the {@link Claims} object
	 * @return the value of the claim extracted from the token
	 */
	private <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
		Claims claims = extractAllClaims(token);
		return claimsResolver.apply(claims);
	}

	/**
	 * Extracts all claims from the given JWT token.
	 * @param token the JWT token from which all claims are to be extracted
	 * @return a {@link Claims} object containing all claims extracted from the token
	 */
	private Claims extractAllClaims(String token) {
		return Jwts.parser()
				.verifyWith(getSigningKey())
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}

	/**
	 * Retrieves the secret key used for signing JWT tokens.
	 * @return a {@link SecretKey} object representing the signing key
	 */
	private SecretKey getSigningKey() {
		return Keys.hmacShaKeyFor(jwtProperties.secret().getBytes());
	}
}
