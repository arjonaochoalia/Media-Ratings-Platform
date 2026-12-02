
package at.liaarjona.mrp.server;

import at.liaarjona.mrp.dto.MediaRequest;
import at.liaarjona.mrp.model.MediaEntry;
import at.liaarjona.mrp.service.MediaService;
import at.liaarjona.mrp.service.TokenService;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Map;

public class MediaHandler extends BaseHandler
        implements HttpHandler {

    private final MediaService mediaService;
    private final TokenService tokenService;

    public MediaHandler(
            MediaService mediaService,
            TokenService tokenService
    ) {
        this.mediaService = mediaService;
        this.tokenService = tokenService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        try {
            String method = exchange.getRequestMethod();
            String path = exchange.getRequestURI().getPath();

            if (method.equals("GET") && path.equals("/media")) {
                sendJson(exchange, 200, mediaService.getAllMedia());
                return;
            }

            if (method.equals("GET") && path.matches("/media/\\d+")) {

                int mediaId = Integer.parseInt(path.substring("/media/".length()));

                var result = mediaService.getMediaById(mediaId);

                if (result.isEmpty()) {
                    sendJson(exchange, 404,
                            Map.of("error", "Media entry not found."));
                    return;
                }

                sendJson(exchange, 200, result.get());
                return;
            }

            if (method.equals("POST") && path.equals("/media")) {

                int creatorId = authenticate(exchange);
                if (creatorId == -1) return;

                String requestBody = new String(
                        exchange.getRequestBody().readAllBytes(),
                        StandardCharsets.UTF_8
                );

                MediaRequest request = objectMapper.readValue(
                        requestBody,
                        MediaRequest.class
                );

                MediaEntry createdMedia = mediaService.create(
                        creatorId,
                        request
                );

                sendJson(exchange, 201, createdMedia);
                return;
            }

            if (method.equals("PUT") && path.matches("/media/\\d+")) {

                int mediaId = Integer.parseInt(path.substring("/media/".length()));

                int creatorId = authenticate(exchange);
                if (creatorId == -1) return;

                String requestBody = new String(
                        exchange.getRequestBody().readAllBytes(),
                        StandardCharsets.UTF_8
                );

                MediaRequest request = objectMapper.readValue(
                        requestBody, MediaRequest.class
                );

                boolean updated = mediaService.update(creatorId, mediaId, request);

                if (!updated) {
                    sendJson(exchange, 404,
                            Map.of("error", "Media entry not found."));
                    return;
                }

                sendJson(exchange, 200,
                        Map.of("message", "Media entry updated."));
                return;
            }

            if (method.equals("DELETE") && path.matches("/media/\\d+")) {

                int mediaId = Integer.parseInt(path.substring("/media/".length()));

                int creatorId = authenticate(exchange);
                if (creatorId == -1) return;

                boolean deleted = mediaService.delete(creatorId, mediaId);

                if (!deleted) {
                    sendJson(exchange, 404,
                            Map.of("error", "Media entry not found."));
                    return;
                }

                sendJson(exchange, 200,
                        Map.of("message", "Media entry deleted."));
                return;
            }

            // Unbekannter Pfad
            if (!path.equals("/media") && !path.matches("/media/\\d+")) {
                sendJson(exchange, 404,
                        Map.of("error", "Endpoint not found."));
                return;
            }

            // Falsche HTTP-Methode
            if (path.equals("/media")) {
                exchange.getResponseHeaders().set("Allow", "GET, POST");
            } else {
                exchange.getResponseHeaders().set("Allow", "GET, PUT, DELETE");
            }

            sendJson(exchange, 405,
                    Map.of("error", "Method not allowed."));

        } catch (JsonProcessingException e) {
            sendJson(exchange, 400,
                    Map.of("error", "Invalid JSON."));

        } catch (IllegalArgumentException e) {
            sendJson(exchange, 400,
                    Map.of("error", e.getMessage()));

        } catch (SQLException e) {
            e.printStackTrace();
            sendJson(exchange, 500,
                    Map.of("error", "Internal server error."));

        } finally {
            exchange.close();
        }
    }

    private int authenticate(HttpExchange exchange) throws IOException {

        String authorization = exchange.getRequestHeaders()
                .getFirst("Authorization");

        if (authorization == null
                || !authorization.startsWith("Bearer ")
                || authorization.substring(7).isBlank()) {

            sendJson(exchange, 401,
                    Map.of("error", "Missing or invalid token."));
            return -1;
        }

        try {
            return tokenService.validateToken(authorization.substring(7));
        } catch (IllegalArgumentException e) {
            sendJson(exchange, 401,
                    Map.of("error", "Invalid or expired token."));
            return -1;
        } catch (SQLException e) {
            sendJson(exchange, 500,
                    Map.of("error", "Internal server error."));
            return -1;
        }
    }
}
