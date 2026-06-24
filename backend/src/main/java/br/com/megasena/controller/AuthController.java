package br.com.megasena.controller;

import br.com.megasena.dto.TokenExchangeRequest;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Proxy seguro para o token exchange do Google OAuth2.
 * O client_secret nunca é exposto ao browser — fica somente no backend.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    @Value("${google.oauth2.client-id}")
    private String clientId;

    @Value("${google.oauth2.client-secret}")
    private String clientSecret;

    @Value("${google.oauth2.token-uri:https://oauth2.googleapis.com/token}")
    private String tokenUri;

    private final ObjectMapper mapper = new ObjectMapper();

    @PostMapping("/exchange")
    public ResponseEntity<Map<String, Object>> exchange(@RequestBody TokenExchangeRequest req) {
        log.info("Token exchange — redirect_uri='{}' code_verifier='{}'",
                req.redirectUri(), StringUtils.hasText(req.codeVerifier()) ? "present" : "absent");

        try {
            // Build form body
            StringBuilder form = new StringBuilder();
            form.append("grant_type=authorization_code");
            form.append("&code=").append(encode(req.code()));
            form.append("&redirect_uri=").append(encode(req.redirectUri()));
            form.append("&client_id=").append(encode(clientId));
            form.append("&client_secret=").append(encode(clientSecret));
            if (StringUtils.hasText(req.codeVerifier())) {
                form.append("&code_verifier=").append(encode(req.codeVerifier()));
            }

            byte[] bodyBytes = form.toString().getBytes(StandardCharsets.UTF_8);
            log.info("POST {} — body length={}", tokenUri, bodyBytes.length);

            HttpURLConnection conn = (HttpURLConnection) new URL(tokenUri).openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            conn.setRequestProperty("Accept", "application/json");
            conn.setDoOutput(true);
            conn.setConnectTimeout(10_000);
            conn.setReadTimeout(10_000);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(bodyBytes);
            }

            int status = conn.getResponseCode();
            InputStream is = status < 400 ? conn.getInputStream() : conn.getErrorStream();
            String responseBody = is == null ? "" : new String(is.readAllBytes(), StandardCharsets.UTF_8);
            log.info("Google response: status={} body={}", status, responseBody);

            if (status == 200) {
                Map<String, Object> tokens = mapper.readValue(responseBody, new TypeReference<>() {});
                return ResponseEntity.ok(tokens);
            } else {
                return ResponseEntity.status(status).body(Map.of(
                        "error",             "token_exchange_failed",
                        "error_description", responseBody
                ));
            }

        } catch (Exception ex) {
            log.error("Token exchange erro inesperado", ex);
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "internal_error", "error_description", ex.getMessage()));
        }
    }

    private static String encode(String value) throws Exception {
        return java.net.URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
