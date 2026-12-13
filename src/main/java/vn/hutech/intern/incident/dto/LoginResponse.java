package vn.hutech.intern.incident.dto;

import java.util.List;

public record LoginResponse(
    String tokenType,
    String accessToken,
    long expiresInSeconds,
    String username,
    List<String> roles
) {
}
