package cl.milsabores.backend.security;

import cl.milsabores.backend.dto.LoginResponse;
import cl.milsabores.backend.model.Usuario;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Service
public class JwtService {
    private final JwtEncoder encoder;
    private final JwtDecoder decoder;
    private final long duracion;

    public JwtService(@Value("${jwt.secret}") String secreto,
                      @Value("${jwt.duracion-segundos:3600}") long duracion) {
        byte[] bytes = secreto.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) throw new IllegalArgumentException("JWT_SECRET debe tener al menos 32 bytes");
        SecretKey clave = new SecretKeySpec(bytes, "HmacSHA256");
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(clave));
        NimbusJwtDecoder verificador = NimbusJwtDecoder.withSecretKey(clave).macAlgorithm(MacAlgorithm.HS256).build();
        verificador.setJwtValidator(JwtValidators.createDefaultWithIssuer("mil-sabores"));
        this.decoder = verificador;
        this.duracion = duracion;
    }

    public LoginResponse generar(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .issuer("mil-sabores")
                .subject(usuario.getEmail())
                .issuedAt(ahora)
                .expiresAt(ahora.plusSeconds(duracion))
                .claim("rol", usuario.getRol().name())
                .build();
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = encoder.encode(JwtEncoderParameters.from(cabecera, datos)).getTokenValue();
        return new LoginResponse(token, "Bearer", duracion, usuario);
    }

    public String obtenerEmail(String token) {
        return decoder.decode(token).getSubject();
    }
}
