package edu.apsu.webserver;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Random;

public class WebServer {

    private static final int PORT = 8000;
    
    private static final Random RANDOM = new Random();

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", PORT), 0);
        server.createContext("/", WebServer::handle);
        server.start();

        System.out.println("Listening on port " + PORT);
        System.out.println("Open http://localhost:" + PORT + " in a browser");
    }

    private static void handle(HttpExchange exchange) throws IOException {

        System.out.println("Request from " + exchange.getRemoteAddress() + " for " + exchange.getRequestURI());

        if (!exchange.getRequestURI().getPath().equals("/")) {
            exchange.sendResponseHeaders(404, -1);
            exchange.close();
            return;
        }

        String[] quotes = {
            "Between stimulus and response there is a space. In that space is our power to choose our response. In our response lies our growth and our freedom.",

            "So here is the happiness trap in a nutshell: to find happiness, we try to avoid or get rid of bad feelings, but the harder we try, the more bad feelings we create. — Russ Harris",

            "Your unhappiness cannot be blamed on your past or your environment. And it isn’t that you lack competence. You just lack courage. One might say you are lacking in the courage to be happy. — Ichiro Kishimi",

            "Surviving a dangerous mother is an unspeakable trauma that is difficult to recognize. Perhaps we cannot see it because deep inside each of us is a little person who remembers the vulnerability of being totally dependent, and the idea that a mother could betray this dependency is terrifying. It strikes a primitive fear in our mammal brain. The helplessness and devastation of life with Third-Degree Mother Hunger is why I believe having a dangerous, frightening mother is the worst childhood adversity of all. — Kelly McDaniel",

            "To regain a sense of mastery when there is ambiguity about a loved one's absence or presence, we must give up trying to find the perfect solution. We must redefine our relationship to the missing person. Most important, we must realize that the confusion we are experiencing is attributable to the ambiguity rather than something we did - or neglected to do. Once we know the source of our helplessness, we are free to begin the coping process. We assess the situation, begin revising our perceptions ... We feel more in charge even though the ambiguity persists. — Pauline Boss"
        };

        int quoteNum = RANDOM.nextInt(quotes.length);
        String message = "<html>"
                + "<h1 style='text-align:center'>Quote " + (quoteNum + 1) + "</h1>"
                + "<p style='text-align:center'>" + quotes[quoteNum] + "</p>"
                + "</html>";

        System.out.println("Sent quote: " + quotes[quoteNum]);
        
        byte[] body = message.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(200, body.length);

        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }
}