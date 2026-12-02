
package at.liaarjona.mrp.service;

import at.liaarjona.mrp.dto.AuthResponse;
import at.liaarjona.mrp.model.User;
import at.liaarjona.mrp.repository.UserRepo;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.SQLException;
import java.util.Optional;

public class UserService {

    private final UserRepo userRepo; //brauchen wir damit Service über das Repo auf die DB zugreifen kann
    private final TokenService tokenService;

    public UserService(UserRepo userRepo, TokenService tokenService) { //UserService soll nicht selbst dafür verantwortlich sein ein UserRepo-Objekt zu erstellen
        this.userRepo = userRepo;
        this.tokenService = tokenService;
    }

    public AuthResponse register(String username, String password)
            throws SQLException {

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Username and password must not be empty."
            );
        }

        if (userRepo.usernameExists(username)) {
            throw new IllegalArgumentException(
                    "Username already exists."
            );
        }

        String passwordHash = BCrypt.hashpw(
                password,
                BCrypt.gensalt() //erzeugt zufälligen Salt -> gleiche pwd unterschiedliche Hashes
        );

        User user = userRepo.create(username, passwordHash);

        String token = tokenService.createToken(user.getId());
        return new AuthResponse(
                user.getId(),
                user.getUsername(),
                token
        );
    }

    public AuthResponse login(String username, String password)
            throws SQLException {

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Username and password must not be empty."
            );
        }

        Optional<User> result = userRepo.findByUsername(username);

        if (result.isEmpty()) {
            throw new IllegalArgumentException(
                    "Invalid username or password."
            );
        }

        User user = result.get();

        if (!BCrypt.checkpw(password, user.getPasswordHash())) {
            throw new IllegalArgumentException(
                    "Invalid username or password."
            );
        }

        String token = tokenService.createToken(user.getId());

        return new AuthResponse(
                user.getId(),
                user.getUsername(),
                token
        );
    }
}
