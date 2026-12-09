package interview.adapter.http;

import interview.Pair;
import interview.RateException;
import interview.RateGetter;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletionException;

/** Translates HTTP requests into calls to the rate service. */
public final class Api {
  /** Status, content type, and body of an HTTP response. */
  public record Response(int status, String contentType, String body) {}

  private final RateGetter service;

  /** Creates an adapter backed by the supplied rate service. */
  public Api(RateGetter service) {
    this.service = service;
  }

  /** Handles a request for a rate or a health check. */
  public Response handle(String method, URI uri) {
    if (uri.getPath().equals("/health")) {
      return new Response(200, "text/plain; charset=utf-8", "ok\n");
    }

    if (!uri.getPath().equals("/rate")) {
      return error(404, "Not found");
    }

    if (!method.equals("GET")) {
      return error(405, "Method not allowed");
    }

    try {
      Map<String, String> query = parseQuery(uri.getRawQuery());
      Pair pair = Pair.parse(query.get("from"), query.get("to"));
      double rate = service.getRate(pair);
      String body =
          "{\"from\":\"" + pair.from() + "\",\"to\":\"" + pair.to() + "\",\"rate\":" + rate + "}\n";
      return new Response(200, "application/json; charset=utf-8", body);
    } catch (RuntimeException failure) {
      Throwable cause = failure;
      while (cause instanceof CompletionException && cause.getCause() != null) {
        cause = cause.getCause();
      }
      if (cause instanceof RateException rateFailure) {
        int status =
            switch (rateFailure.code()) {
              case INVALID_PAIR -> 400;
              case UNSUPPORTED_PAIR -> 422;
              case PROVIDER -> 502;
              case NOT_IMPLEMENTED -> 501;
            };
        return error(status, rateFailure.getMessage());
      }

      if (cause instanceof IllegalArgumentException) {
        return error(400, "Invalid request");
      }

      return error(500, "Internal server error");
    }
  }

  private static Map<String, String> parseQuery(String raw) {
    Map<String, String> result = new HashMap<>();
    if (raw == null || raw.isEmpty()) {
      return result;
    }

    for (String parameter : raw.split("&")) {
      String[] parts = parameter.split("=", 2);
      String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
      String value = parts.length == 2 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "";
      result.putIfAbsent(key, value);
    }

    return result;
  }

  private static Response error(int status, String message) {
    String escaped =
        message
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t");
    return new Response(
        status, "application/json; charset=utf-8", "{\"error\":\"" + escaped + "\"}\n");
  }
}
