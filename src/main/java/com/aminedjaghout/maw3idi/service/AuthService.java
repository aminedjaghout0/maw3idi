package com.aminedjaghout.maw3idi.service;

import com.aminedjaghout.maw3idi.dto.AuthDtos.AuthResponse;
import com.aminedjaghout.maw3idi.dto.AuthDtos.LoginRequest;
import com.aminedjaghout.maw3idi.dto.AuthDtos.RegisterRequest;
import com.aminedjaghout.maw3idi.entity.Business;
import com.aminedjaghout.maw3idi.entity.UserAccount;
import com.aminedjaghout.maw3idi.exception.SlugAlreadyTakenException;
import com.aminedjaghout.maw3idi.repository.BusinessRepository;
import com.aminedjaghout.maw3idi.repository.UserAccountRepository;
import com.aminedjaghout.maw3idi.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Registration and login. Registration creates BOTH the tenant (a
 * Business with a unique, URL-friendly slug) and its owner account in
 * one transaction.
 */
@Service
public class AuthService {

    private final BusinessRepository businessRepository;
    private final UserAccountRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(BusinessRepository businessRepository,
                       UserAccountRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.businessRepository = businessRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }

        String slug = uniqueSlug(slugify(request.businessName()));

        Business business = Business.builder()
                .slug(slug)
                .name(request.businessName())
                .description(request.description())
                .phone(request.phone())
                .address(request.address())
                .build();
        business = businessRepository.save(business);

        UserAccount user = UserAccount.builder()
                .email(request.email().toLowerCase(Locale.ROOT))
                .passwordHash(passwordEncoder.encode(request.password()))
                .fullName(request.fullName())
                .business(business)
                .build();
        user = userRepository.save(user);

        String token = jwtService.issueToken(user.getEmail());
        return new AuthResponse(token, user.getEmail(), user.getFullName(),
                business.getSlug(), business.getName());
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        UserAccount user = userRepository.findByEmail(request.email().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password."));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password.");
        }
        String token = jwtService.issueToken(user.getEmail());
        return new AuthResponse(token, user.getEmail(), user.getFullName(),
                user.getBusiness().getSlug(), user.getBusiness().getName());
    }

    /** "Salon Nour & Co!" → "salon-nour-co", with -2, -3… if taken. */
    private String uniqueSlug(String base) {
        String candidate = base;
        int suffix = 1;
        while (businessRepository.existsBySlug(candidate)) {
            suffix++;
            candidate = base + "-" + suffix;
            if (suffix > 100) {
                throw new SlugAlreadyTakenException("Could not derive a unique URL for this business name.");
            }
        }
        return candidate;
    }

    static String slugify(String input) {
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", ""); // strip accents (é → e)
        String slug = normalized.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        if (slug.isBlank() || slug.length() < 2) {
            slug = "business"; // defensive fallback for exotic names
        }
        return slug;
    }
}
