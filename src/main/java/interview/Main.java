package interview;

import interview.adapter.http.Api;
import interview.adapter.http.ApiServer;
import interview.adapter.provider.FixtureProvider;
import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;

/** Wires the rate service with the HTTP adapter and fixture provider. */
public final class Main {
  /** Runs the in-process demo or starts the HTTP server with {@code --serve}. */
  public static void main(String[] args) throws Exception {
    Api api = new Api(new Service(new FixtureProvider(), Clock.systemUTC(), Duration.ofMinutes(1)));
    if (Arrays.asList(args).contains("--serve")) {
      ApiServer server = new ApiServer(api, 8080);
      Runtime.getRuntime().addShutdownHook(new Thread(server::close));
      server.start();
      System.out.println("Interview API listening on port 8080");
      new CountDownLatch(1).await();
      return;
    }

    for (String path : new String[] {"/health", "/rate?from=EUR&to=USD"}) {
      Api.Response response = api.handle("GET", URI.create(path));
      System.out.printf("%s -> HTTP %d %s", path, response.status(), response.body());
    }
  }
}
