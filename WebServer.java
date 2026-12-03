import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/** Tiny local web server (built-in JDK, no framework): java WebServer -> http://localhost:8080 */
public class WebServer {
    private static final ClinicScheduler scheduler = new ClinicScheduler();

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/", ex -> {
            if (!ex.getRequestURI().getPath().equals("/")) { send(ex, 404, "text/plain", "Not found"); return; }
            byte[] page = Files.readAllBytes(Paths.get("index.html"));
            ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
            ex.sendResponseHeaders(200, page.length);
            try (OutputStream os = ex.getResponseBody()) { os.write(page); }
        });

        server.createContext("/api/book", ex -> {
            Map<String, String> f = formData(ex);
            try {
                Appointment a = scheduler.book(f.get("patientId"), f.get("name"),
                        f.get("date"), f.get("time"), f.get("reason"));
                send(ex, 200, "application/json", json(true, "CONFIRMED: Appointment #" + a.getId()
                        + " booked for " + a.getPatient().getName() + " on " + a.getDate() + " at " + a.getTime() + "."));
            } catch (SlotConflictException e) {
                send(ex, 200, "application/json", json(false, "CONFLICT: " + e.getMessage()));
            } catch (IllegalArgumentException e) {
                send(ex, 200, "application/json", json(false, "ERROR: " + e.getMessage()));
            }
        });

        server.createContext("/api/cancel", ex -> {
            Map<String, String> f = formData(ex);
            try {
                scheduler.cancel(Integer.parseInt(f.getOrDefault("id", "").trim()));
                send(ex, 200, "application/json", json(true, "Appointment cancelled. Slot is free again."));
            } catch (NumberFormatException e) {
                send(ex, 200, "application/json", json(false, "ERROR: Invalid appointment ID."));
            } catch (IllegalArgumentException e) {
                send(ex, 200, "application/json", json(false, "ERROR: " + e.getMessage()));
            }
        });

        server.createContext("/api/list", ex -> {
            String q = ex.getRequestURI().getQuery();
            String date = "";
            if (q != null && q.startsWith("date=")) date = URLDecoder.decode(q.substring(5), StandardCharsets.UTF_8);
            StringBuilder sb = new StringBuilder("[");
            boolean first = true;
            for (Appointment a : scheduler.listByDate(date)) {
                if (!first) sb.append(",");
                first = false;
                sb.append("{\"id\":").append(a.getId())
                  .append(",\"time\":\"").append(esc(a.getTime())).append("\"")
                  .append(",\"patient\":\"").append(esc(a.getPatient().toString())).append("\"")
                  .append(",\"reason\":\"").append(esc(a.getReason())).append("\"")
                  .append(",\"status\":\"").append(esc(a.getStatus())).append("\"}");
            }
            send(ex, 200, "application/json", sb.append("]").toString());
        });

        server.start();
        System.out.println("MedSlot running. Open http://localhost:8080  (Ctrl+C to stop)");
    }

    // ---------- helpers ----------
    private static Map<String, String> formData(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> map = new HashMap<>();
        for (String pair : body.split("&")) {
            if (pair.isEmpty()) continue;
            String[] kv = pair.split("=", 2);
            map.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                    kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "");
        }
        return map;
    }

    private static String json(boolean ok, String message) {
        return "{\"ok\":" + ok + ",\"message\":\"" + esc(message) + "\"}";
    }

    private static String esc(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
    }

    private static void send(HttpExchange ex, int code, String type, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) { os.write(bytes); }
    }
}
