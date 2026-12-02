package com.mycompany.app;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/**
 * Simple web server that listens on a port and serves an HTML page.
 */
public class App {

    private static final String MESSAGE = "Hello World!";
    private static final int PORT = 9090;

    public App() {}

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                String html = "<!DOCTYPE html>"
                        + "<html><head><title>My App</title></head>"
                        + "<body style='font-family:sans-serif;text-align:center;margin-top:50px;'>"
                        + "<h1>" + MESSAGE + "</h1>"
                        + "<p>Running on port " + PORT + "</p>"
                        + "</body></html>";

                byte[] response = html.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                exchange.sendResponseHeaders(200, response.length);

                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response);
                }
            }
        });

        server.start();
        System.out.println("Server started on port " + PORT);
        System.out.println("Open http://localhost:" + PORT + " in your browser");
    }

    public String getMessage() {
        return MESSAGE;
    }
}
