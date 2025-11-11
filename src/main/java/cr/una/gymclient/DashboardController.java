package cr.una.gymclient;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import javafx.fxml.FXMLLoader;      
import javafx.scene.Parent;         
import javafx.scene.Scene;          
import javafx.stage.Modality;      
import javafx.stage.Stage;          


public class DashboardController {
  @FXML private TextArea txtOutput;
  private final HttpClient http = HttpClient.newHttpClient();

  @FXML
  public void onReserve() {
    try {
      HttpRequest req = HttpRequest.newBuilder()
          .uri(URI.create("http://localhost:8080/api/reservations?memId=1&clsId=10"))
          .POST(HttpRequest.BodyPublishers.noBody())
          .build();
      HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
      txtOutput.appendText("REST (" + res.statusCode() + "): " + res.body() + "\n");
    } catch (Exception e) {
      txtOutput.appendText("ERROR REST: " + e.getMessage() + "\n");
    }
  }

  @FXML
  public void onCheckSpots() {
    try (Socket s = new Socket("127.0.0.1", 5050);
         var out = new PrintWriter(s.getOutputStream(), true);
         var in = new BufferedReader(new InputStreamReader(s.getInputStream()))) {
      out.println("CUPOS 10");
      String reply = in.readLine();
      txtOutput.appendText("SOCKET: " + reply + "\n");
    } catch (Exception e) {
      txtOutput.appendText("ERROR SOCKET: " + e.getMessage() + "\n");
    }
  }

  @FXML
  private void onOpenClasses() {
    try {
      FXMLLoader fx = new FXMLLoader(getClass().getResource("/fxml/ClassesView.fxml"));
      Parent root = fx.load();

      Stage st = new Stage();
      st.initModality(Modality.NONE);
      st.setTitle("Clases del Gimnasio");
      st.setScene(new Scene(root));
      st.show();
    } catch (Exception e) {
      txtOutput.appendText("ERROR UI: " + e.getMessage() + "\n");
      e.printStackTrace();
    }
  }
}
