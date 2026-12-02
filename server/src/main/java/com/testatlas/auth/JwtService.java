package com.testatlas.auth;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.testatlas.common.ApiException;
import com.testatlas.common.CurrentUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class JwtService {

    private static final Base64.Encoder ENCODER = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DECODER = Base64.getUrlDecoder();

    private final byte[] secret;
    private final long ttlMillis;
    private final ObjectMapper objectMapper;

    public JwtService(@Value("${app.jwt.secret}") String secret,
                      @Value("${app.jwt.ttl-minutes:720}") long ttlMinutes,
                      ObjectMapper objectMapper) {
        this.secret = secret.getBytes(StandardCharsets.UTF_8);
        this.ttlMillis = ttlMinutes * 60_000L;
        this.objectMapper = objectMapper;
    }

    public String issue(long userId, String username, String role) {
        try {
            String header = ENCODER.encodeToString(objectMapper.writeValueAsBytes(
                    Map.of("alg", "HS256", "typ", "JWT")));

            long now = System.currentTimeMillis();
            Map<String, Object> claims = new LinkedHashMap<>();
            claims.put("sub", String.valueOf(userId));
            claims.put("username", username);
            claims.put("role", role);
            claims.put("iat", now / 1000);
            claims.put("exp", (now + ttlMillis) / 1000);
            String payload = ENCODER.encodeToString(objectMapper.writeValueAsBytes(claims));

            String signingInput = header + "." + payload;
            return signingInput + "." + ENCODER.encodeToString(hmac(signingInput));
        } catch (Exception e) {
            throw new IllegalStateException("签发 token 失败", e);
        }
    }

    public CurrentUser parse(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                throw new ApiException(401, "token 格式错误");
            }
            String signingInput = parts[0] + "." + parts[1];
            if (!MessageDigest.isEqual(hmac(signingInput), DECODER.decode(parts[2]))) {
                throw new ApiException(401, "token 签名无效");
            }

            Map<String, Object> claims = objectMapper.readValue(
                    DECODER.decode(parts[1]), new TypeReference<Map<String, Object>>() {
                    });
            long exp = ((Number) claims.get("exp")).longValue();
            if (System.currentTimeMillis() / 1000 > exp) {
                throw new ApiException(401, "token 已过期");
            }
            return new CurrentUser(
                    Long.parseLong((String) claims.get("sub")),
                    (String) claims.get("username"),
                    (String) claims.get("role"));
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw new ApiException(401, "token 解析失败");
        }
    }

    private byte[] hmac(String input) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret, "HmacSHA256"));
        return mac.doFinal(input.getBytes(StandardCharsets.UTF_8));
    }
}
