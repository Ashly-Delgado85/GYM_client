package cr.una.gymclient.net;

import java.io.*;
import java.net.Socket;

public class RealtimeClient {
  public static String queryAvail(long clsId) throws IOException {
    try (Socket s = new Socket("localhost", 5050);
         BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
         PrintWriter out = new PrintWriter(new OutputStreamWriter(s.getOutputStream()), true)) {
      out.println("QUERY_AVAIL " + clsId);
      return in.readLine(); 
    }
  }
}
