package com.axel.chat;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class App {
    private static final List<String> msg = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        System.out.println("El servidor esta iniciado en el http://localhost:8080");
        server.createContext("/", new HttpHandler() {
            @Override
            public void handle(HttpExchange ex) throws IOException {
                byte[] response = java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("index.html"));
                ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
                ex.sendResponseHeaders(200, response.length);
                ex.getResponseBody().write(response);
                ex.getResponseBody().close();
            }
        });

        server.createContext("/enviar", new EnviandoHa());
        server.createContext("/mensaje", new MsgHa());

        server.start();
    }

    static class EnviandoHa implements HttpHandler {
        public void handle(HttpExchange ex) throws IOException {
            if (!"GET".equals(ex.getRequestMethod())) {
                ex.sendResponseHeaders(405, -1);
                return;
            }

            String que = ex.getRequestURI().getQuery();
            String[] par = que != null ? que.split("&") : new String[0];
            String usseewa = "";
            String mensaje = "";

            for (String pari : par) {
                String[] llave = pari.split("=");
                if (llave.length == 2) {
                    String llaves = llave[0];
                    String val = URLDecoder.decode(llave[1], StandardCharsets.UTF_8);
                    if (llaves.equals("usuario"))
                        usseewa = val;
                    if (llaves.equals("mensaje"))
                        mensaje = val;
                }
            }

            if (!usseewa.isEmpty() && !mensaje.isEmpty()) {
                msg.add("<div class='msg'><b>" + usseewa + ":</b> " + mensaje + "</div>");
            }

            ex.sendResponseHeaders(200, 0);
            OutputStream os = ex.getResponseBody();
            os.write("OK".getBytes());
            os.close();
        }
    }

    static class MsgHa implements HttpHandler {
        public void handle(HttpExchange exa) throws IOException {
            StringBuilder res = new StringBuilder();
            for (String mm : msg) {
                res.append(mm);
            }
            byte[] dat = res.toString().getBytes(StandardCharsets.UTF_8);
            exa.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
            exa.sendResponseHeaders(200, dat.length);
            OutputStream ooo = exa.getResponseBody();
            ooo.write(dat);
            ooo.close();
        }
    }
}