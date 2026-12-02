
package at.liaarjona.mrp.server;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

public class HttpServer_mrp {

    private final int port;
    private final UserHandler userHandler;
    private final MediaHandler mediaHandler;

    private HttpServer server;

    public HttpServer_mrp(
            int port,
            UserHandler userHandler,
            MediaHandler mediaHandler
    ) {
        this.port = port;
        this.userHandler = userHandler;
        this.mediaHandler = mediaHandler;
    }

    public void start() throws IOException {

        server = HttpServer.create(
                new InetSocketAddress(port),
                0
        );

        // Anfragen an /users an UserHandler weiterleiten
        server.createContext("/users", userHandler);
        server.createContext("/media", mediaHandler);

        // Standard-Executor verwenden
        server.setExecutor(null);

        server.start();

        System.out.println(
                "Server running on http://localhost:" + port
        );
    }
}
