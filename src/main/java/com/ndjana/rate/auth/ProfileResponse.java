package com.ndjana.rate.auth;

import com.ndjana.rate.models.User;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProfileResponse {

    private long id;
    private byte[] profile_picture;
    private byte[] cover_video;
    private List<String> musical_genres = new ArrayList<>();

}
