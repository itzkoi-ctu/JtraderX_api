package com.JTraderX.services.user;

import com.JTraderX.domain.AccountStatus;
import com.JTraderX.domain.VerificationType;
import com.JTraderX.model.*;
import com.JTraderX.repository.RoleRepository;
import com.JTraderX.repository.UserRepository;
import com.JTraderX.repository.WatchlistRepository;
import com.JTraderX.request.UpdateUserProfileRequest;
import com.JTraderX.request.UserCreationRequest;
import com.JTraderX.response.UserResponse;

import com.JTraderX.security.JwtUtils;
import com.JTraderX.services.verificationcode.VerificationCodeService;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;


import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService{

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;
    private final JwtUtils jwtUtils;
    private final VerificationCodeService verificationCodeService;
    private final WatchlistRepository watchlistRepository;
    private final Cloudinary cloudinary;
    @Override
    @Transactional
    public UserResponse createUser(UserCreationRequest request) {
        Role userRole= Optional.ofNullable(roleRepository.findByName("ROLE_USER"))
                .orElseThrow(() -> new EntityNotFoundException("Role not found!"));
        return Optional.of(request)
                .filter(user -> !userRepository.existsByEmail(request.getEmail()))
                .map(request1 -> {
                    User user = new User();
                    user.setFullName(request1.getFullName());
                    user.setEmail(request1.getEmail());
                    user.setPhoneNumber(request1.getPhoneNumber());
                    user.setPassword(passwordEncoder.encode(request1.getPassword()));
                    user.setVerified(false);
                    user.setTwoFactorAuth(new TwoFactorAuth());
                    user.setRoles(Set.of(userRole));
                    Wallet wallet= new Wallet();
                    wallet.setUser(user);
                    wallet.setBalance(BigDecimal.ZERO);
                    user.setWallet(wallet);
                    user.setCreatedAt(LocalDateTime.now());
                    user.setAccountStatus(AccountStatus.ACTIVE);
                    userRepository.save(user);
                    WatchList userWatchlist= new WatchList();
                    userWatchlist.setUser(user);
                    watchlistRepository.save(userWatchlist);
                    UserResponse userResponse = convertToUserResponse(user);
                return userResponse;

                }).orElseThrow( () -> new EntityExistsException("Email already exists!"));

    }




    @Override
    public User findUserProfileByJwt(String jwt) throws Exception {

        String userId= jwtUtils.getUserIdFromToken(jwt);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User does not exist"));
        return user;
    }

    @Override
    public UserResponse findUserByEmail(String email) {
        User user = Optional.ofNullable(userRepository.findByEmail(email))
                .orElseThrow(() -> new EntityNotFoundException("User does not exist"));
        UserResponse response= convertToUserResponse(user);

        return  response;
    }

    @Override
    public UserResponse findUserById(String userId)  {
        User user= userRepository.findById(userId)
                .orElseThrow(()-> new EntityNotFoundException("User not found!"));
        UserResponse userResponse= convertToUserResponse(user);
        return userResponse;
    }

    @Override
    public User enableTwoFactorAurhentication(VerificationType verificationType, String sendTo, User user) {

        TwoFactorAuth twoFactorAuth = new TwoFactorAuth();
        twoFactorAuth.setEnabled(true);
        twoFactorAuth.setSendTo(verificationType);

        user.setTwoFactorAuth(twoFactorAuth);

        return userRepository.save(user);
    }

    @Override
    public User disableTwoFactorAuthentication(String jwt, String otp) throws Exception {
        User user = findUserProfileByJwt(jwt);
        VerificationCode verificationCode = verificationCodeService.getVerificationCodeByUser(user.getId());

        String actualOtp = verificationCode.getOtp();
        String sendTo = verificationCode.getVerificationType()
                .equals(VerificationType.EMAIL) ? verificationCode.getEmail() : verificationCode.getMobile();

        if (!actualOtp.equals(otp)) {
            throw new Exception("Invalid OTP!");
        }

        user.getTwoFactorAuth().setEnabled(false);
        user.setTwoFactorAuth(user.getTwoFactorAuth());
        verificationCodeService.deleteVerificationCode(verificationCode);
        return userRepository.save(user);
    }


    @Override
    public User findEntityUserByEmail(String email) {
        return Optional.ofNullable(userRepository.findByEmail(email))
                .orElseThrow(() -> new EntityNotFoundException("User does not exist"))
                ;
    }

    @Override
    public Page<UserResponse> getUsersAdmin(int page, int size, String search, AccountStatus accountStatus) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("fullName").ascending());

        Page<User> userPage = userRepository.findAllWithFilters(search, accountStatus, pageable);

        return userPage.map(this::convertToUserResponse);
    }

    @Override
    @Transactional
    public User uploadUserAvatar(String userId, MultipartFile file) throws IOException {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            throw new EntityNotFoundException("User not found");
        }
        User user = userOpt.get();
        // Upload file to Cloudinary
        Map uploadResult = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.emptyMap());
        String avatarUrl = (String) uploadResult.get("secure_url");
        user.setAvatarUrl(avatarUrl);

        return userRepository.save(user);
    }

    @Override
    public User updateUserProfile(String userId, UpdateUserProfileRequest dto) throws IOException {
        User updatedUser= userRepository.findById(userId)
                .orElseThrow(() ->  new EntityNotFoundException("User not found!"));

        if(dto.getAvatarUrl()!= null){
            Map uploadResult = cloudinary.uploader().upload(dto.getAvatarUrl().getBytes(), ObjectUtils.emptyMap());
            String avatarUrl = (String) uploadResult.get("secure_url");
            updatedUser.setAvatarUrl(avatarUrl);
        }
        updatedUser.setPhoneNumber(dto.getPhoneNumber());
        updatedUser.setFullName(dto.getFullName());

        return userRepository.save(updatedUser);
    }

    @Override
    public User findEntityUserById(String id) {
        return (userRepository.findById(id))
                .orElseThrow(() -> new EntityNotFoundException("User dose not exist"))
                ;
    }

    @Override
    public User updatePassword(User user, String newPassword) {

        user.setPassword(newPassword);

        return userRepository.save(user);
    }

    public UserResponse convertToUserResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getRoles().stream()
                        .map(Role::getName)
                        .toList(),
                user.getAccountStatus()
        );
    }



}
