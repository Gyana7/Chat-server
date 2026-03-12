package com.vis.Nio_Core_ChatServer.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@RequiredArgsConstructor
public class RequestGetToken extends Request {
    private String userName;
    @NonNull
    private String jwtToken;
}
