package io.github.nihattekiner.framework.api.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response of POST /auth. On success only {@code token} is set; on failure restful-booker returns
 * {@code reason} instead (with HTTP 200, see BUG-API-001).
 */
@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AuthResponse {

    private String token;
    private String reason;
}
