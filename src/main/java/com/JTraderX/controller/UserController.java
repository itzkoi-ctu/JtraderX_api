package com.JTraderX.controller;


import com.JTraderX.repository.UserRepository;
import com.JTraderX.request.ForgotPasswordTokenRequest;
import com.JTraderX.domain.VerificationType;
import com.JTraderX.model.ForgotPasswordToken;
import com.JTraderX.model.User;
import com.JTraderX.model.VerificationCode;
import com.JTraderX.request.OtpRequest;
import com.JTraderX.request.ResetPasswordRequest;
import com.JTraderX.request.UpdateUserProfileRequest;
import com.JTraderX.response.*;
import com.JTraderX.services.EmailService;
import com.JTraderX.services.forgotpassword.ForgotPasswordService;
import com.JTraderX.services.user.UserService;
import com.JTraderX.services.verificationcode.VerificationCodeService;
import com.JTraderX.utils.OTPUtils;
import jakarta.mail.MessagingException;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("${api.prefix}/users")
public class UserController {
    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    @Autowired
    private UserService userService;

    @Autowired
    private EmailService emailService;

//    private String jwt;

    @Autowired
    private VerificationCodeService verificationCodeService;

    @Autowired
    private ForgotPasswordService forgotPasswordService;

    @Autowired
    private UserRepository userRepository;
    @GetMapping("/profile/user")
    public ResponseEntity<ApiResponse> getUserProfile(@RequestHeader("Authorization") String jwt) throws Exception {
            User user = userService.findUserProfileByJwt(jwt);
            return ResponseEntity.ok().body(new ApiResponse<>(HttpStatus.OK.value(), "User detail", user));


    }

    @PostMapping("/verification/{verificationType}/send-otp")
    public ResponseEntity<String> sendVerificationOtp(@RequestHeader("Authorization") String jwt,
                                                      @PathVariable VerificationType verificationType) {
        try {
            User user = userService.findUserProfileByJwt(jwt);

            VerificationCode verificationCode = verificationCodeService
                    .findVerificationCodeByUser(user.getId())
                    .orElseGet(() -> verificationCodeService.sendVerificationCode(user, verificationType));

            if (verificationType.equals(VerificationType.EMAIL)) {
                emailService.sendVerificationOtpEmail(user.getEmail(), verificationCode.getOtp());
            }

            return ResponseEntity.ok("Verification OTP sent successfully!");
        } catch (Exception e) {
            log.error("Failed to send verification OTP", e);
            return ResponseEntity.badRequest().body("Verification OTP failed to send!");
        }
    }



    @PatchMapping("/enable-two-factor/verify-otp")
    public ResponseEntity<?> enableTwoFactorAuthentication(@RequestBody OtpRequest otp,
                                                              @RequestHeader("Authorization") String jwt){
        System.out.println("OTP: "+ otp);
        try {
            User user = userService.findUserProfileByJwt(jwt);
            VerificationCode verificationCode = verificationCodeService.getVerificationCodeByUser(user.getId());
            String sendTo = verificationCode.getVerificationType().
                            equals(VerificationType.EMAIL) ? verificationCode.getEmail() : verificationCode.getMobile();
            boolean isVerified = verificationCode.getOtp().equals(otp.getOtp());

            if(isVerified){
                User updatedUser = userService.enableTwoFactorAurhentication(
                                                                verificationCode.getVerificationType(),
                                                                sendTo,
                                                                user);

                verificationCodeService.deleteVerificationCode(verificationCode);
                return  ResponseEntity.ok().body(new ApiResponse<>(HttpStatus.OK.value(), "enable", true));
            }
            throw new Exception("Invalid OTP!");
        }
        catch (Exception e){


            return ResponseEntity.ok().body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Invalid OTP!"));

        }
    }



    @PatchMapping("/disable-two-factor/verify-otp")
    public ResponseEntity<?> disableTwoFactorAuthentication(@RequestBody OtpRequest request,
                                                               @RequestHeader("Authorization") String jwt) {
        try {
            User updatedUser = userService.disableTwoFactorAuthentication(jwt, request.getOtp());
            return  ResponseEntity.ok().body(new ApiResponse<>(HttpStatus.OK.value(), "disable", true));
        } catch (Exception e) {
            return ResponseEntity.ok().body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), "Invalid OTP!"));

        }
    }


    @PostMapping("/reset-password/send-otp")
    public ResponseEntity<ApiResponse> sendForgotPasswordOtp(@Valid @RequestBody ForgotPasswordTokenRequest request) throws MessagingException {
        ForgotPasswordResponse response = forgotPasswordService.sendPasswordResetOtp(request);
        return ResponseEntity.ok().body(new ApiResponse<>(HttpStatus.OK.value(), "Sent OTP successfully", response));
    }

    @PostMapping("/reset-password/verify-otp")
    public ResponseEntity<ApiResponse> verifyForgotPasswordOtp(
            @RequestBody ResetPasswordRequest request,
            @RequestParam String sessionId) {
        ForgotPasswordResponse response = forgotPasswordService.verifyForgotPasswordToken(sessionId, request.getOtp(), request.getNewPassword() );
        return ResponseEntity.ok().body(new ApiResponse(HttpStatus.OK.value(), "OTP is verified", response));
    }

//    @PostMapping("/reset-password")
//    public ResponseEntity<ApiResponse> resetPassword(@RequestBody ResetPasswordRequest request){
//        forgotPasswordService.resetPassword(request.getTokenId(), request.getNewPassword());
//        return ResponseEntity.ok().body(new ApiResponse(HttpStatus.OK.value(), "Password has been reset"));
//    }



    @GetMapping("/user/{userId}/user")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable String userId){

        UserResponse response= userService.findUserById(userId);
        return ResponseEntity.ok().body(new ApiResponse<>(HttpStatus.OK.value(),"Information of user "+ userId, response));
    }

    @GetMapping("/user")
    public ResponseEntity<ApiResponse<UserResponse>> getUserByEmail(@RequestParam String email){
        log.info("email request: "+ email);
        UserResponse response= userService.findUserByEmail(email);
        return ResponseEntity.ok().body(new ApiResponse<>(HttpStatus.OK.value(),"Information of user "+ email, response));
    }

    @PostMapping("/{userId}/avatar")
    public ResponseEntity<ApiResponse<User>> uploadAvatar(
            @PathVariable("userId") String userId,
            @RequestParam("file") MultipartFile file) throws IOException {

        User updatedUser = userService.uploadUserAvatar(userId, file);
        return ResponseEntity.ok(new ApiResponse<>(HttpStatus.OK.value(), "Avatar updated", updatedUser));

    }

    @PostMapping("/{userId}/update-profile")
    public ResponseEntity<ApiResponse> updateUser(
            @PathVariable String userId,
            @ModelAttribute UpdateUserProfileRequest request) throws IOException {
        User updatedUser= userService.updateUserProfile(userId,request);
        return ResponseEntity.ok(new ApiResponse<>(HttpStatus.OK.value(), "User updated", updatedUser));


    }






    // @PatchMapping("/auth/users/reset-password/verify-otp")
    // public ResponseEntity<ApiResponse> resetPassword( @RequestParam String id,
    //                                                   @RequestBody ResetPasswordRequest request ){
    //     try {

    //         ForgotPasswordToken forgotPasswordToken = forgotPasswordService.findById(id);
    //         boolean isVerified = forgotPasswordToken.getOtp().equals(request.getOtp());

    //         if(isVerified){
    //             userService.updatePassword(forgotPasswordToken.getUser(),request.getPassword());
    //             ApiResponse apiResponse = new ApiResponse();
    //             apiResponse.setMessage("Password update successfully!");
    //             return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    //         }

    //         throw new Exception("Invalid OTP!");
    //     }
    //     catch (Exception e){
    //         ApiResponse errorResponse = new ApiResponse();
    //         errorResponse.setMessage("Failed to reset password!");
    //         System.out.println("Failed to reset password: " + e.getMessage());

    //         return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);

    //     }
    // }

}
