package com.example.chromapulse;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/** Talks to the Supabase REST API. Always call from a background thread. */
public class ApiClient {

    private static HttpURLConnection open(String path, String method) throws IOException {
        URL url = new URL(ApiConfig.BASE_URL + "/rest/v1/" + path);
        HttpURLConnection c = (HttpURLConnection) url.openConnection();
        c.setRequestMethod(method);
        c.setConnectTimeout(8000);
        c.setReadTimeout(8000);
        c.setRequestProperty("apikey", ApiConfig.API_KEY);
        if (ApiConfig.API_KEY.startsWith("eyJ")) {
            c.setRequestProperty("Authorization", "Bearer " + ApiConfig.API_KEY);
        }
        c.setRequestProperty("Content-Type", "application/json");
        return c;
    }

    /** POST one score. Throws if offline or the server refuses. */
    public static void postScore(String player, int score, String mode, String date)
            throws Exception {
        HttpURLConnection c = open("scores", "POST");
        c.setRequestProperty("Prefer", "return=minimal");
        c.setDoOutput(true);

        JSONObject o = new JSONObject();
        o.put("player", player);
        o.put("score", score);
        o.put("mode", mode);
        o.put("played_at", date);

        try (OutputStream os = c.getOutputStream()) {
            os.write(o.toString().getBytes("UTF-8"));
        }
        int code = c.getResponseCode();
        c.disconnect();
        if (code < 200 || code >= 300) throw new IOException("HTTP " + code);
    }

    /** GET the global top 10 as ready-to-show strings. */
    public static List<String> fetchTop() throws Exception {
        HttpURLConnection c = open("scores?select=player,score,mode&order=score.desc&limit=10", "GET");
        int code = c.getResponseCode();
        if (code != 200) {
            c.disconnect();
            throw new IOException("HTTP " + code);
        }
        BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream(), "UTF-8"));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line);
        br.close();
        c.disconnect();

        JSONArray arr = new JSONArray(sb.toString());
        List<String> out = new ArrayList<>();
        for (int i = 0; i < arr.length(); i++) {
            JSONObject o = arr.getJSONObject(i);
            out.add((i + 1) + ".  " + o.optString("player") + "  -  "
                    + o.optInt("score") + "  (" + o.optString("mode") + ")");
        }
        return out;
    }
}