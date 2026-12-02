package com.aminedjaghout.maw3idi.service;

import com.aminedjaghout.maw3idi.dto.OwnerDtos.OwnerProfileResponse;
import com.aminedjaghout.maw3idi.dto.OwnerDtos.UpdateProfileRequest;
import com.aminedjaghout.maw3idi.entity.UserAccount;
import com.aminedjaghout.maw3idi.repository.UserAccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The owner's own profile & public business info. */
@Service
public class OwnerProfileService {

    private final CurrentUserService currentUser;
    private final UserAccountRepository userRepository;

    public OwnerProfileService(CurrentUserService currentUser,
                               UserAccountRepository userRepository) {
        this.currentUser = currentUser;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public OwnerProfileResponse get() {
        UserAccount user = currentUser.requireUser();
        var business = user.getBusiness();
        return new OwnerProfileResponse(
                business.getId(), business.getSlug(), business.getName(),
                business.getDescription(), business.getPhone(), business.getAddress(),
                user.getEmail(), user.getFullName());
    }

    @Transactional
    public OwnerProfileResponse update(UpdateProfileRequest request) {
        UserAccount user = currentUser.requireUser();
        var business = user.getBusiness();
        business.setName(request.name());
        business.setDescription(request.description());
        business.setPhone(request.phone());
        business.setAddress(request.address());
        userRepository.save(user); // cascades the business update
        return get();
    }
}
