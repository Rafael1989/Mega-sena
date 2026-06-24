package br.com.megasena.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

public record TokenExchangeRequest(
        @NotBlank @JsonProperty("code")         String code,
        @NotBlank @JsonProperty("redirectUri")  String redirectUri,
                  @JsonProperty("codeVerifier") String codeVerifier
) {}
