import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;

public class App {
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/", exchange -> {
            byte[] reponse = "Bonjour depuis le backend V2 !".getBytes("UTF-8");
            exchange.sendResponseHeaders(200, reponse.length);
            exchange.getResponseBody().write(reponse);
            exchange.close();
        });
        server.start();
        System.out.println("Backend demarre sur le port 8080");
    }
}
