package interview.adapter.http;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Serves the HTTP adapter over a network connection. */
public final class ApiServer implements AutoCloseable {
  private final HttpServer server;
  private final ExecutorService executor;

  /** Creates an HTTP server that binds to the given port. */
  public ApiServer(Api api, int port) throws IOException {
    server = HttpServer.create(new InetSocketAddress(port), 0);
    executor = Executors.newVirtualThreadPerTaskExecutor();
    server.setExecutor(executor);
    server.createContext(
        "/",
        exchange -> {
          try (exchange) {
            Api.Response response =
                api.handle(exchange.getRequestMethod(), exchange.getRequestURI());
            byte[] body = response.body().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", response.contentType());
            if (response.status() == 405) {
              exchange.getResponseHeaders().set("Allow", "GET");
            }

            exchange.sendResponseHeaders(response.status(), body.length);
            exchange.getResponseBody().write(body);
          }
        });
  }

  /** Starts accepting HTTP requests. */
  public void start() {
    server.start();
  }

  @Override
  public void close() {
    server.stop(0);
    executor.shutdownNow();
  }
}
