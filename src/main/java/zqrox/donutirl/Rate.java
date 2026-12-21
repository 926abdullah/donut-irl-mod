package zqrox.donutirl;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

/** Holds the USD price of 1B in-game money. Config: config/donutirl.json */
public final class Rate {
    public static volatile double usdPerBillion = 10.0;
    private static String rateUrl = "";
    private static int refreshMinutes = 10;

    public static void init() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("donutirl.json");
        try {
            if (!Files.exists(file)) {
                Files.writeString(file, """
                    {
                      "usdPerBillion": 10.0,
                      "rateUrl": "",
                      "refreshMinutes": 10
                    }
                    """);
            }
            JsonObject o = new Gson().fromJson(Files.readString(file), JsonObject.class);
            if (o.has("usdPerBillion")) usdPerBillion = o.get("usdPerBillion").getAsDouble();
            if (o.has("rateUrl")) rateUrl = o.get("rateUrl").getAsString();
            if (o.has("refreshMinutes")) refreshMinutes = Math.max(1, o.get("refreshMinutes").getAsInt());
        } catch (Exception e) {
            System.err.println("[DonutIRL] config error: " + e);
        }
        if (!rateUrl.isBlank()) {
            Thread t = new Thread(Rate::loop, "DonutIRL-rate");
            t.setDaemon(true);
            t.start();
        }
    }

    /** rateUrl must return JSON like {"usdPer1B": 10.5} */
    private static void loop() {
        HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
        while (true) {
            try {
                HttpRequest req = HttpRequest.newBuilder(URI.create(rateUrl)).timeout(Duration.ofSeconds(10)).GET().build();
                String body = http.send(req, HttpResponse.BodyHandlers.ofString()).body();
                JsonObject o = new Gson().fromJson(body, JsonObject.class);
                if (o.has("usdPer1B")) usdPerBillion = o.get("usdPer1B").getAsDouble();
            } catch (Exception e) {
                System.err.println("[DonutIRL] rate fetch failed: " + e);
            }
            try { Thread.sleep(refreshMinutes * 60_000L); } catch (InterruptedException ignored) { return; }
        }
    }
}
