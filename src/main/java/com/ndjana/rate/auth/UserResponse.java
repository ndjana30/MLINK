package com.ndjana.rate.auth;

import com.ndjana.rate.models.*;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserResponse {
        private Long id; // want the id to be unique
        private String Sex;
        private String country;
        private String town;
        private String region;
        private String firstname;
        private String lastname;
        private String ApiKey;
        public String email;
        private String password;
        private Role role;
        private AccountType accountType;
        private String youtubeLink;
        private String spotifyLink;
        private String yearsOfExperience;
        private String structureName;
        private String structureWebSite;
        private String phoneNumber;
        private List<ProfessionalGenre> professionalGenres= new ArrayList<>();
        private List<ArtistGenre> artistGenres= new ArrayList<>();
        private Gallerie gallerie;
        private Biographie biographie;


}
