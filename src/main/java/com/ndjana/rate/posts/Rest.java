package com.ndjana.rate.posts;

import com.ndjana.rate.auth.ProfileResponse;
import com.ndjana.rate.auth.UserResponse;
import com.ndjana.rate.models.*;
import com.ndjana.rate.repositories.*;
import jakarta.annotation.Nullable;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@RestController
@RequestMapping("/api/v1/posts")
@RequiredArgsConstructor
public class Rest {

    private final BiographieRepo biographieRepo;
    private final UserRepository userRepository;
    private final ProfileRepo profileRepo;
    private final GalleryRepo galleryRepo;



    @PostMapping("create-bio")
    public ResponseEntity<?> createBiography(@RequestBody BiographieRequest biographieRequest) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        Optional<User> user  = userRepository.findByEmail(userDetails.getUsername());
        if (user.isPresent())
        {
            var bio = Biographie.builder()
                    .user(user.get())
                    .text(biographieRequest.getText())
                    .build();
            biographieRepo.save(bio);
            user.get().setBiographie(bio);
            userRepository.save(user.get());
            return new ResponseEntity<>("Bio created", HttpStatus.CREATED);
        }
        return new ResponseEntity<>("User not existing",HttpStatus.BAD_REQUEST);


    }

    @PutMapping("modify-profile")
    public Object modifyProfile(
            @RequestBody ProfileRequest profileRequest
    )
    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assert authentication != null;
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        assert userDetails != null;
        Optional<User> user  = userRepository.findByEmail(userDetails.getUsername());
        if (user.isPresent())
        {

            try{
                Profile profile = user.get().getProfile();
                profile.setProfile_picture(profileRequest.getProfile_picture());
                profile.setCover_video(profileRequest.getCover_video());
                profile.setMusical_genres(profileRequest.getMusical_genres());
                profile.setUser(user.get());
                profileRepo.save(profile);
                return new ResponseEntity<>("Profile updated", HttpStatus.OK);
            }
            catch (Exception e)
            {
                return new ResponseEntity<>("Could not modify profile, because: "+e.getMessage(),HttpStatus.OK);
            }

        }
        return new ResponseEntity<>("User not authenticated",HttpStatus.FORBIDDEN);
    }

    @PutMapping("gallery-modify")
    @Transactional
    public ResponseEntity<?> modifyGallery(@RequestParam("medias") MultipartFile[] data) throws IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return new ResponseEntity<>("Unauthorized", HttpStatus.UNAUTHORIZED);
        }

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        assert userDetails != null;
        Optional<User> user = userRepository.findByEmail(userDetails.getUsername());

        if (user.isPresent()) {
            Gallerie gallerie = user.get().getGallerie();
            if (gallerie == null) {
                return new ResponseEntity<>("Gallery not found for user", HttpStatus.NOT_FOUND);
            }

            for (MultipartFile file : data) {
                if (!file.isEmpty()) {
                    Media media = Media.builder()
                            .data(file.getBytes())
                            .build();
                    gallerie.addMedia(media);
                }
            }
            galleryRepo.save(gallerie);
            return new ResponseEntity<>("Gallery Updated", HttpStatus.OK);
        }
        return new ResponseEntity<>("User not present", HttpStatus.FORBIDDEN);
    }

    @GetMapping("gallery-view")
    public Object ViewGallery() throws IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assert authentication != null;
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        assert userDetails != null;
        Optional<User> user  = userRepository.findByEmail(userDetails.getUsername());
        if(user.isPresent())
        {
            Gallerie gallerie = user.get().getGallerie();
            List<Media> medias = gallerie.getMedias();
            List<String> objects = new ArrayList<>();

            for(Media file : medias)
            {
                System.out.println(Arrays.toString(file.getData()) +" NEXT FILE: ");
                objects.add(Arrays.toString(file.getData()));
            }

            return new ResponseEntity<>(objects,HttpStatus.OK);
        }
        return new ResponseEntity<>("User not present",HttpStatus.FORBIDDEN);
    }


    @PostMapping("modifyArtist-genres")
    public Object modifyArtistGenres(
            @RequestParam("musical_genres") List<ArtistGenre> musical_genres
    )

    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assert authentication != null;
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        assert userDetails != null;
        Optional<User> user  = userRepository.findByEmail(userDetails.getUsername());
        if (user.isPresent())
        {
            try{
                user.get().addArtistGenres(musical_genres);
                return new ResponseEntity<>("Artist genre updated", HttpStatus.OK);
            }
            catch (Exception e)
            {
                return new ResponseEntity<>("Could not modify artist genre, because: "+e.getMessage(),HttpStatus.OK);
            }

        }
        return new ResponseEntity<>("User not authenticated",HttpStatus.FORBIDDEN);
    }

    @PostMapping("modifyProfessional-genres")
    public Object modifyProfessionalGenres(
            @RequestParam("professional_genres") List<ProfessionalGenre> professional_genres
    )

    {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assert authentication != null;
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        assert userDetails != null;
        Optional<User> user  = userRepository.findByEmail(userDetails.getUsername());
        if (user.isPresent())
        {
            try{
                user.get().addProfessionalGenres(professional_genres);
                return new ResponseEntity<>("Professional genre updated", HttpStatus.OK);
            }
            catch (Exception e)
            {
                return new ResponseEntity<>("Could not modify Professional genre, because: "+e.getMessage(),HttpStatus.OK);
            }

        }
        return new ResponseEntity<>("User not authenticated",HttpStatus.FORBIDDEN);
    }
    @GetMapping("user-details")
    public ResponseEntity<?> getUserDetails()
    {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assert authentication != null;
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        assert userDetails != null;
        Optional<User> user = userRepository.findByEmail(userDetails.getUsername());
        if (user.isPresent())
        {

            return new ResponseEntity<>(
                    UserResponse.builder()
                            .accountType(user.get().getAccountType())
                            .ApiKey(user.get().getApiKey())
                            .artistGenres(user.get().getArtistGenres())
                            .country(user.get().getCountry())
                            .email(user.get().getUsername())
                            .firstname(user.get().getFirstname())
                            .id(user.get().getId())
                            .lastname(user.get().getLastname())
                            .phoneNumber(user.get().getPhoneNumber())
                            .professionalGenres(user.get().getProfessionalGenres())
                            .region(user.get().getRegion())
                            .Sex(user.get().getSex())
                            .spotifyLink(user.get().getSpotifyLink())
                            .structureName(user.get().getStructureName())
                            .structureWebSite(user.get().getStructureWebSite())
                            .town(user.get().getTown())
                            .yearsOfExperience(user.get().getYearsOfExperience())
                            .youtubeLink(user.get().getYoutubeLink())
                            .build()
                    ,HttpStatus.OK);
        }
        else{
            return new ResponseEntity<>("user not connected or user unknown",HttpStatus.FORBIDDEN);
        }
    }

    @GetMapping("user-profile")
    public ResponseEntity<?> getUserProfile()
    {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assert authentication != null;
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        assert userDetails != null;
        Optional<User> user = userRepository.findByEmail(userDetails.getUsername());
        if (user.isPresent())
        {

            return new ResponseEntity<>(ProfileResponse.builder()
                    .cover_video(user.get().getProfile().getCover_video())
                    .musical_genres(user.get().getProfile().getMusical_genres())
                    .profile_picture(user.get().getProfile().getProfile_picture())
                    .id(user.get().getProfile().getId())
                    .build(),HttpStatus.OK);
        }
        else{
            return new ResponseEntity<>("user not connected or user unknown",HttpStatus.FORBIDDEN);
        }
    }



}
