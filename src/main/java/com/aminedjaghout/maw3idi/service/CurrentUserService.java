package com.aminedjaghout.maw3idi.service;

import com.aminedjaghout.maw3idi.entity.Business;
import com.aminedjaghout.maw3idi.entity.UserAccount;
import com.aminedjaghout.maw3idi.exception.ResourceNotFoundException;
import com.aminedjaghout.maw3idi.repository.UserAccountRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Resolves the authenticated owner (email from the JWT) and their
 * tenant. Every owner endpoint goes through here, which is what makes
 * tenant isolation systematic: data is always fetched *by business id*,
 * never by raw entity id alone.
 */
@Service
public class CurrentUserService {

    private final UserAccountRepository userRepository;

    public CurrentUserService(UserAccountRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** @return the authenticated user's account. */
    @Transactional(readOnly = true)
    public UserAccount requireUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new ResourceNotFoundException("Authentication required.");
        }
        return userRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Account no longer exists."));
    }

    @Transactional(readOnly = true)
    public Business requireBusiness() {
        return requireUser().getBusiness();
    }

    public Long requireBusinessId() {
        return requireBusiness().getId();
    }
}
