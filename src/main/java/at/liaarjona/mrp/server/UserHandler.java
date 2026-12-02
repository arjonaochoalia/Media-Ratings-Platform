
package at.liaarjona.mrp.server;

import at.liaarjona.mrp.dto.AuthRequest;
import at.liaarjona.mrp.dto.AuthResponse;
import at.liaarjona.mrp.service.UserService;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Map;

public class UserHandler extends BaseHandler
        implements HttpHandler {

    private final UserService userService;

    public UserHandler(UserService userService) {
        this.userService = userService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        try {
            //HTTP-Methode überprüfen (POST, GET,...)
            String method = exchange.getRequestMethod();

            if (!method.equals("POST")) {
                exchange.getResponseHeaders().set("Allow", "POST");
                sendJson(exchange, 405,
                        Map.of("error", "Method not allowed."));
                return;
            }

            //URI hat noch Query-Parameter und Pfad nicht mehr
            String path = exchange.getRequestURI().getPath();

            //Request-Body auslesen
            String requestBody = new String(
                    exchange.getRequestBody().readAllBytes(),
                    StandardCharsets.UTF_8
            );

            AuthRequest request = objectMapper.readValue(
                    requestBody,
                    AuthRequest.class
            );

            AuthResponse response;
            int statusCode;

            if (path.equals("/users/register")) {

                response = userService.register(
                        request.getUsername(),
                        request.getPassword()
                );

                statusCode = 201; //Created

            } else if (path.equals("/users/login")) {

                response = userService.login(
                        request.getUsername(),
                        request.getPassword()
                );

                statusCode = 200; //OK

            } else {
                sendJson(exchange, 404, //Not found
                        Map.of("error", "Endpoint not found."));
                return;
            }

            //AuthResponse als JSON zurückschicken
            sendJson(exchange, statusCode, response);

        } catch (JsonProcessingException e) {

            sendJson(exchange, 400, //Bad request
                    Map.of("error", "Invalid JSON."));

        } catch (IllegalArgumentException e) {

            String message = e.getMessage();
            int statusCode = 400;

            //könnten von UserService kommen (login, register)
            if ("Invalid username or password.".equals(message)) {
                statusCode = 401; //Unauthorized
            } else if ("Username already exists.".equals(message)) {
                statusCode = 409; //Conflict
            }

            sendJson(exchange, statusCode,
                    Map.of("error", message));

        } catch (SQLException e) {

            e.printStackTrace();

            sendJson(exchange, 500, //Internal server error
                    Map.of("error", "Internal server error."));

        } finally {
            exchange.close();
        }
    }
}
