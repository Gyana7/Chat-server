package com.vis.Nio_Core_ChatServer.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class RequestMessage extends Request{

    private String userFrom;

    private String userTo;

    private String message;
}
