package com.avocadotech.assetsledger.security;


import com.avocadotech.assetsledger.auth.dto.AuthResponseDto;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class TokenService {
    /** iat only has second precision; a login right after a logout needs milliseconds to be told apart. */
    private static final String ISSUED_AT_MILLIS = "iat_ms";

    private final JwtEncoder jwtEncoder;
    private  final Duration expiration;

    public TokenService(JwtEncoder jwtEncoder, @Value("${app.jwt.expiration-minutes}") long expirationMinutes ){
        this.jwtEncoder = jwtEncoder;
        this.expiration = Duration.ofMinutes(expirationMinutes);
    }
    public AuthResponseDto issue(AuthenticatedUser user){
        Instant now = Instant.now();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("assetsledger")
                .subject(user.getId().toString())
                .issuedAt(now)
                .claim(ISSUED_AT_MILLIS, now.toEpochMilli())
                .expiresAt(now.plus(expiration))
                .claim("role", user.getRole())
                .build();

        String token = jwtEncoder
                .encode(JwtEncoderParameters.from(header, claims))
                .getTokenValue();

        return new AuthResponseDto(token, "Bearer", expiration.toSeconds(), user.getAccountStatus());
    }

    /** Falls back to iat for tokens issued before iat_ms existed. */
    static Instant issuedAt(Jwt jwt){
        return jwt.getClaim(ISSUED_AT_MILLIS) instanceof Number millis
                ? Instant.ofEpochMilli(millis.longValue())
                : jwt.getIssuedAt();
    }

}
