import com.sun.net.httpserver.*;
import java.io.*;
import java.net.InetSocketAddress;


public class ServerProgram {

    public static void main(String[] args) throws Exception {

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/register", new RegisterHandler());

        server.start();
        System.out.println("Server running at http://localhost:8080");
    }
}

class RegisterHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        Headers headers = exchange.getResponseHeaders();
        headers.add("Access-Control-Allow-Origin", "*");
        headers.add("Access-Control-Allow-Methods", "POST, OPTIONS");
        headers.add("Access-Control-Allow-Headers", "Content-Type");

        // Handle CORS preflight
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(200, -1);
            return;
        }

        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        String response;

        try {
            // Read body
            InputStream is = exchange.getRequestBody();
            String body = new String(is.readAllBytes()).trim();

            if (body.isEmpty()) {
                response = "Empty request body";
                exchange.sendResponseHeaders(400, response.length());
            } else {
                // VERY basic JSON parsing (still not recommended)
                body = body.replace("{", "")
                        .replace("}", "")
                        .replace("\"", "");

                String name = "", email = "", phone = "";

                for (String part : body.split(",")) {
                    String[] pair = part.split(":");
                    if (pair.length < 2) continue;

                    switch (pair[0].trim()) {
                        case "name": name = pair[1].trim(); break;
                        case "email": email = pair[1].trim(); break;
                        case "phone": phone = pair[1].trim(); break;
                    }
                }

                FileWriter fw = new FileWriter("students.txt", true);
                fw.write(name + "," + email + "," + phone + "\n");
                fw.close();

                response = "Student registered: " + name;
                exchange.sendResponseHeaders(200, response.getBytes().length);
            }

        } catch (Exception e) {
            response = "Server error: " + e.getMessage();
            exchange.sendResponseHeaders(500, response.length());
        }

        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }


}