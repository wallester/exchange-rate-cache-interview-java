package interview;

import static org.junit.jupiter.api.Assertions.*;
import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import org.junit.jupiter.api.Test;

class EnvironmentTest {
    @Test
    void health() {
        Api api = new Api(new Service(new FixtureProvider(), Clock.systemUTC(), Duration.ofMinutes(1)));
        Api.Response response = api.handle("GET", URI.create("/health"));
        assertEquals(200, response.status());
        assertEquals("ok\n", response.body());
    }

    @Test
    void apiAdapter() {
        Api api = new Api(pair -> {
            assertEquals(new Pair("EUR", "USD"), pair);
            return 1.1;
        });
        Api.Response response = api.handle("GET", URI.create("/rate?from=%20eur%20&to=uSd"));
        assertEquals(200, response.status());
        assertEquals("{\"from\":\"EUR\",\"to\":\"USD\",\"rate\":1.1}\n", response.body());
    }
}
