package com.JTraderX.services.user;

import com.JTraderX.domain.AccountStatus;
import com.JTraderX.domain.VerificationType;
import com.JTraderX.model.User;
import com.JTraderX.request.UpdateUserProfileRequest;
import com.JTraderX.request.UserCreationRequest;
import com.JTraderX.response.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface UserService {

     UserResponse createUser(UserCreationRequest request);
     User findUserProfileByJwt(String jwt) throws Exception;
     UserResponse findUserByEmail(String email);
     UserResponse findUserById(String userId);

     User enableTwoFactorAurhentication(VerificationType verificationType, String sendTo, User user);

    User disableTwoFactorAuthentication(String jwt, String otp) throws Exception;

     User findEntityUserByEmail(String email);

     Page<UserResponse> getUsersAdmin(int page, int size, String search, AccountStatus accountStatus);

    User uploadUserAvatar(String userId, MultipartFile file) throws IOException;
     User updateUserProfile(String userId, UpdateUserProfileRequest dto) throws IOException;
    User findEntityUserById(String email);

    User updatePassword(User user, String newPassword);
}
