package com.prativa.digital_wallet_api.service;

import com.prativa.digital_wallet_api.dto.*;
import com.prativa.digital_wallet_api.entity.*;
import com.prativa.digital_wallet_api.repository.*;
import com.prativa.digital_wallet_api.security.JwtService;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;

@Service
public class AuthService {
    private final UserRepository users;
    private final WalletRepository wallets;
    private final PasswordEncoder encoder;
    private final AuthenticationManager manager;
    private final JwtService jwt;

    public AuthService(UserRepository users, WalletRepository wallets, PasswordEncoder encoder,
                       AuthenticationManager manager, JwtService jwt) {
        this.users = users; this.wallets = wallets; this.encoder = encoder;
        this.manager = manager; this.jwt = jwt;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        var email = req.email().toLowerCase();
        if (req.role() == Role.ROLE_ADMIN) throw new IllegalArgumentException("Cannot register as admin");
        if (users.existsByEmail(email)) throw new IllegalArgumentException("Email already registered");
        var user = new User();
        user.setFullName(req.fullName().trim());
        user.setEmail(email);
        user.setPassword(encoder.encode(req.password()));
        user.setRole(req.role() == null ? Role.ROLE_USER : req.role());
        users.save(user);
        var wallet = new Wallet();
        wallet.setUser(user);
        wallet.setBalance(new BigDecimal("0.00"));
        wallet.setStatus(WalletStatus.ACTIVE);
        wallets.save(wallet);
        return response(user);
    }

    public AuthResponse login(LoginRequest req) {
        var email = req.email().toLowerCase();
        manager.authenticate(new UsernamePasswordAuthenticationToken(email, req.password()));
        return response(users.findByEmail(email).orElseThrow());
    }

    private AuthResponse response(User u) {
        return new AuthResponse(jwt.generate(u), u.getId(), u.getFullName(), u.getEmail(), u.getRole());
    }
}
