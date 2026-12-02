
package at.liaarjona.mrp;

import at.liaarjona.mrp.repository.UserRepo;
import at.liaarjona.mrp.repository.TokenRepo;
import at.liaarjona.mrp.repository.MediaRepo;

import at.liaarjona.mrp.service.UserService;
import at.liaarjona.mrp.service.TokenService;
import at.liaarjona.mrp.service.MediaService;

import at.liaarjona.mrp.server.UserHandler;
import at.liaarjona.mrp.server.MediaHandler;
import at.liaarjona.mrp.server.HttpServer_mrp;

public class Main {

    public static void main(String[] args) throws Exception {

        // Repositories
        UserRepo userRepo = new UserRepo();
        TokenRepo tokenRepo = new TokenRepo();
        MediaRepo mediaRepo = new MediaRepo();

        // Services
        TokenService tokenService = new TokenService(tokenRepo);

        UserService userService = new UserService(
                userRepo,
                tokenService
        );

        MediaService mediaService = new MediaService(mediaRepo);

        // Handler
        UserHandler userHandler = new UserHandler(userService);

        MediaHandler mediaHandler = new MediaHandler(
                mediaService,
                tokenService
        );

        // Server starten
        HttpServer_mrp server = new HttpServer_mrp(
                8080,
                userHandler,
                mediaHandler
        );

        server.start();
    }
}
