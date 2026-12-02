
package at.liaarjona.mrp.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

public abstract class BaseHandler {

    protected final ObjectMapper objectMapper = new ObjectMapper();

    protected void sendJson(
            HttpExchange exchange,
            int statusCode,
            Object response
    ) throws IOException {

        String json = objectMapper.writeValueAsString(response);

        byte[] responseBytes = json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/json; charset=UTF-8"
        );

        exchange.sendResponseHeaders(statusCode, responseBytes.length);

        exchange.getResponseBody().write(responseBytes);
    }
}
