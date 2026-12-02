package at.liaarjona.mrp.service;

import at.liaarjona.mrp.repository.TokenRepo;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Optional;

public class TokenService {
    private final TokenRepo tokenRepo;

    public TokenService(TokenRepo tokenRepo) {
        this.tokenRepo = tokenRepo;
    }

    public String createToken(int userId) throws SQLException {

        String token = generateToken();

        String tokenHash = hashToken(token);

        // Ablaufdatum festlegen (24 Stunden)
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(24);

        tokenRepo.save(tokenHash, userId, expiresAt);

        return token;
    }

    public int validateToken(String token) throws SQLException {

        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Invalid token.");
        }

        String tokenHash = hashToken(token);

        Optional<Integer> userId = tokenRepo.findValidUserId(tokenHash);

        if (userId.isEmpty()) {
            throw new IllegalArgumentException("Invalid or expired token.");
        }

        return userId.get();
    }

    private String generateToken() {
        byte[] randomBytes = new byte[32];

        //SecureRandom erzeugt sichere Byte-Zufallswerte
        SecureRandom secureRandom = new SecureRandom();
        //nextBytes füllt den Array mit random Byte-Werten
        secureRandom.nextBytes(randomBytes);

        //um Daten als Token über HTTP zu veschicken ist ein Byte-Array nicht praktisch
        //benutzen Base64 um die Daten in eine Textdarstellung (String) umzuwandeln
        return Base64.getUrlEncoder() //damit Zeichen verwendet werden die in einer URL nicht problematisch sind
                .withoutPadding() //damit Auffüllzeichen wie = am Ende weggelassen werden
                .encodeToString(randomBytes); //Byte-Array -> Base64-String Umwandlung
    }

    private String hashToken(String token) {
        try {
            //erstellt ein SHA-256-Hasher-Objekt (hier SHA statt BCrypt weil es schneller hasht)
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest( //berechnet den SHA-256-Hash aus den Bytes
                    token.getBytes(StandardCharsets.UTF_8) //digest() arbeitet mit Bytes dswg wieder von String -> Byte umwandeln
            );

            //wandeln Bytes in Hexadezimal um, um Hash als Text in der DB zu speichern
            return HexFormat.of().formatHex(hashBytes); //of() Factory-Methode, liefert passend konfiguriertes HexFormat-Objekt

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e); //werfen andere Exception weil SHA-256 eigentlich verfügbar sein sollte falls nicht dann Konfigurations- oder Laufzeitproblem
        }
    }
}