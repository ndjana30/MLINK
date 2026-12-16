package com.ndjana.rate.auth;

import com.ndjana.rate.config.JwtService;
import com.ndjana.rate.models.*;
import com.ndjana.rate.repositories.GalleryRepo;
import com.ndjana.rate.repositories.ProfileRepo;
import com.ndjana.rate.repositories.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository repository;
    private final ProfileRepo profileRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final OtpService otpService;
    private final UserRepository userRepository;
    private final GalleryRepo galleryRepo;
    private final ExecutorService executor = Executors.newFixedThreadPool(4);

//    @Transactional(rollbackOn = Exception.class)
//    public AuthenticationResponse register(RegisterRequest request) {
//
//        var user = User.builder()
//                .firstname(request.getFirstName())
//                .lastname(request.getLastName())
//                .email(request.getEmail())
//                .password(passwordEncoder.encode(request.getPassword()))
//                .role(Role.USER)
//                .phoneNumber(request.getPhoneNumber())
//                .accountType(request.getAccountType())
//                .region(request.getRegion())
//                .country(request.getCountry())
//                .town(request.getTown())
//                .spotifyLink(request.getSpotifyLink())
//                .youtubeLink(request.getYoutubeLink())
//                .Sex(request.getSex())
//                .verified(false)
//                .build();
//
//        try{
//            otpService.generateAndSendOtp(request.getEmail(), request.getPhoneNumber());
//
//        }catch (Exception e){
//            log.error("Failed to generate or send OTP for : {}",request.getEmail(),e);
//            return AuthenticationResponse.builder()
//                    .token("null")
//                    .message("OTP FAILED")
//                    .build();
//        }
//
//        var profile = Profile.builder()
//                .user(user)
//                .build();
////                profileRepo.save(profile);
//        user.setProfile(profile);
//        System.out.println("set user profile");
//
//        var gallery = Gallerie.builder()
//                .user(user)
//                .build();
//        user.setGallerie(gallery);
//        System.out.println("set user gallery");
//
//        var bio = Biographie.builder()
//                .text("Nouvelle(New) BIO")
//                .user(user)
//                .build();
//        user.setBiographie(bio);
//        System.out.println("set user bio");
//        userRepository.save(user);
//        System.out.println("persisted user");
//        profileRepo.save(profile);
//        System.out.println("persisted profile");
//
//        return AuthenticationResponse.builder()
//                .token(null)
//                .message("OTP_SENT")
//                .build();
////userRepository.save(user);
//
//// Assign profile to user
//
//
//    }

@Transactional(rollbackOn = Exception.class)
public AuthenticationResponse Mockregister(RegisterRequest request) {
//    for (User user : userRepository.findAll()) {
//        if (user.getUsername().equals(request.getEmail())) {
//            return AuthenticationResponse.builder().token(null).message("Username is already taken!").build();
//        }
//
//    }

    Optional<User> u = userRepository.findByEmail(request.getEmail());
    if(u.isPresent()) {
        return AuthenticationResponse.builder()
                .token(null)
                .message("Username is already taken!")
                .build();
    }
    else {
        var user = User.builder()
                .firstname(request.getFirstName())
                .lastname(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.USER)
                .phoneNumber(request.getPhoneNumber())
                .accountType(request.getAccountType())
                .region(request.getRegion())
                .country(request.getCountry())
                .town(request.getTown())
                .spotifyLink(request.getSpotifyLink())
                .youtubeLink(request.getYoutubeLink())
                .Sex(request.getSex())
                .verified(false)
                .build();

        var profile = Profile.builder()
                .user(user)
                .build();
        user.setProfile(profile);

        var gallery = Gallerie.builder()
                .user(user)
                .build();
        user.setGallerie(gallery);

        var bio = Biographie.builder()
                .text("Nouvelle(New) BIO")
                .user(user)
                .build();
        user.setBiographie(bio);

        userRepository.save(user);
        profileRepo.save(profile);

        return AuthenticationResponse.builder()
                .token(null)
                .message("OTP_SENT")
                .build();
    }
}

public ResponseEntity<AuthenticationResponse> sendFailedResponse()
{
    return new ResponseEntity<>(AuthenticationResponse.builder()
            .token(null)
            .message("OTP_FAILED")
            .build(),HttpStatus.BAD_REQUEST);

}

//public CompletableFuture<?> sendOtpThenSaveAll(RegisterRequest request)
//{
//    return CompletableFuture.runAsync(
//            ()->otpService.generateAndSendOtp(request.getEmail(), request.getPhoneNumber()),executor
//    ).thenRunAsync(
//            ()->Mockregister(request),executor
//    ).exceptionally(ex->{
//        log.error(ex.getLocalizedMessage().toUpperCase(),new ResponseEntity<>("Could not send OTP because:"+ex.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR));
//        sendFailedResponse();
//        return null;
//    });
//}

    public CompletableFuture<ResponseEntity<AuthenticationResponse>> sendOtpThenSaveAll(RegisterRequest request) {
        return CompletableFuture.supplyAsync(() -> {
                    otpService.generateAndSendOtp(request.getEmail(), request.getPhoneNumber());
                    return request; // passes request forward only if OTP succeeded
                }, executor)
                .thenApplyAsync(req -> {
                    AuthenticationResponse authResponse = Mockregister(req);
                    return ResponseEntity.ok(authResponse);
                }, executor)
                .exceptionally(ex -> {
                    Throwable cause = (ex instanceof CompletionException && ex.getCause() != null)
                            ? ex.getCause()
                            : ex;
                    log.error("OTP or registration failed: {}", cause.getMessage(), cause);
                    return sendFailedResponse();
                });
    }




@Transactional(rollbackOn = Exception.class)
public AuthenticationResponse register(RegisterRequest request) {
    try {
        otpService.generateAndSendOtp(request.getEmail(), request.getPhoneNumber());
    } catch (Exception e) {
        log.error("Failed to generate or send OTP for: {}", request.getEmail(), e);
        TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
        return AuthenticationResponse.builder()
                .token(null)
                .message("OTP_FAILED")
                .build();
    }

    var user = User.builder()
            .firstname(request.getFirstName())
            .lastname(request.getLastName())
            .email(request.getEmail())
            .password(passwordEncoder.encode(request.getPassword()))
            .role(Role.USER)
            .phoneNumber(request.getPhoneNumber())
            .accountType(request.getAccountType())
            .region(request.getRegion())
            .country(request.getCountry())
            .town(request.getTown())
            .spotifyLink(request.getSpotifyLink())
            .youtubeLink(request.getYoutubeLink())
            .Sex(request.getSex())
            .verified(false)
            .build();

    var profile = Profile.builder()
            .user(user)
            .build();
    user.setProfile(profile);

    var gallery = Gallerie.builder()
            .user(user)
            .build();
    user.setGallerie(gallery);

    var bio = Biographie.builder()
            .text("Nouvelle(New) BIO")
            .user(user)
            .build();
    user.setBiographie(bio);

    userRepository.save(user);
    profileRepo.save(profile);

    return AuthenticationResponse.builder()
            .token(null)
            .message("OTP_SENT")
            .build();
}

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );
        var user = repository.findByEmail(request.getEmail())
                .orElseThrow();
        var jwtToken = jwtService.generateToken(user);
        return AuthenticationResponse.builder()
                .token(jwtToken)
                .message("AUTHENTICATED")
                .build();
    }

    public AuthenticationResponse verifyOtp(VerifyOtpRequest request) {
        boolean ok = otpService.validateOtp(request.getEmail(), request.getCode());
        if (!ok) {
            return AuthenticationResponse.builder().token(null).message("INVALID_OTP").build();
        }
        var user = repository.findByEmail(request.getEmail()).orElseThrow();
        user.setVerified(true);
        repository.save(user);
        var jwtToken = jwtService.generateToken(user);
        return AuthenticationResponse.builder().token(jwtToken).message("VERIFIED").build();
    }
}
