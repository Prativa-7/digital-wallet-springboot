package com.prativa.digital_wallet_api.security;

import com.prativa.digital_wallet_api.entity.User;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import java.time.*;

@Service
public class JwtService {
    private final JwtEncoder encoder;
    private final long minutes;
    public JwtService(JwtEncoder encoder,
            @org.springframework.beans.factory.annotation.Value("${app.jwt.expiration-minutes:60}") long minutes) {
        this.encoder = encoder; this.minutes = minutes;
    }

    public String generate(User user) {
        var now = Instant.now();
        var claims = JwtClaimsSet.builder().subject(user.getEmail()).claim("role", user.getRole().name())
                .issuedAt(now).expiresAt(now.plus(Duration.ofMinutes(minutes))).build();
        return encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }
}