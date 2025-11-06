package com.example.shoppingapplicationbeckend.dto;

import lombok.*;

@Getter@Setter
@NoArgsConstructor
public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private Long id;
    private String username;
    private String email;
    private Object authorities;

    public JwtResponse(String accessToken, Long id, String username, String email, Object authorities) {
        this.token = accessToken;
        this.id = id;
        this.username = username;
        this.email = email;
        this.authorities = authorities;
    }
}