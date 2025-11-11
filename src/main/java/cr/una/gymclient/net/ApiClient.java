package cr.una.gymclient.net;

import cr.una.gymclient.dto.GymClassDto;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

public class ApiClient {
  private static final String BASE = "http://localhost:8080";
  private static final Duration TIMEOUT = Duration.ofSeconds(8);

  private final HttpClient http = HttpClient.newHttpClient();
  private final Gson gson = new Gson();

 

  
  public int getAvailable(long clsId) throws Exception {
    HttpRequest req = HttpRequest.newBuilder()
        .uri(URI.create(BASE + "/api/reservations/available/" + clsId))
        .timeout(Duration.ofSeconds(5))
        .GET()
        .build();

    HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    if (res.statusCode() != 200) {
      throw new IllegalStateException("HTTP " + res.statusCode() + ": " + res.body());
    }
    String body = res.body().trim();
    try {
      return Integer.parseInt(body);
    } catch (NumberFormatException nfe) {
      throw new IllegalStateException("Respuesta no numérica: " + body);
    }
  }

  
  public void createReservation(long memId, long clsId) throws Exception {
    createReservation(memId, clsId, 1);
  }

  
  public void createReservation(long memId, long clsId, int qty) throws Exception {
    String url = BASE + "/api/reservations?memId=" + memId + "&clsId=" + clsId + "&qty=" + qty;
    HttpRequest req = HttpRequest.newBuilder()
        .uri(URI.create(url))
        .timeout(TIMEOUT)
        .POST(HttpRequest.BodyPublishers.noBody())
        .build();

    HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    if (res.statusCode() / 100 != 2) { 
      throw new IllegalStateException("HTTP " + res.statusCode() + ": " + res.body());
    }
  
  }

 
  public void cancelReservation(long rsvId) throws Exception {
    String url = BASE + "/api/reservations/" + rsvId;
    HttpRequest req = HttpRequest.newBuilder()
        .uri(URI.create(url))
        .timeout(TIMEOUT)
        .DELETE()
        .build();

    HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    if (res.statusCode() / 100 != 2) { 
      throw new IllegalStateException("HTTP " + res.statusCode() + ": " + res.body());
    }
  }


  public List<GymClassDto> getClasses() throws Exception {
    HttpRequest req = HttpRequest.newBuilder()
        .uri(URI.create(BASE + "/api/classes"))
        .timeout(Duration.ofSeconds(5))
        .GET()
        .build();

    HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    if (res.statusCode() != 200) {
      throw new IllegalStateException("HTTP " + res.statusCode() + ": " + res.body());
    }

    Type listType = new TypeToken<List<GymClassDto>>() {}.getType();
    return gson.fromJson(res.body(), listType);
  }
}
