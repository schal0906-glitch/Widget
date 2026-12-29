package com.example.wetterwidget;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class Weather {

    public static class Data {
        public String location;
        public double temperature;
        public double feelsLike;
        public int weatherCode;
        public double windSpeed;
    }

    public static Data fetchCurrent(double lat, double lon, String name) throws Exception {
        String url = "https://api.open-meteo.com/v1/forecast?latitude=" + lat + "&longitude=" + lon
                + "&current=temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m"
                + "&forecast_days=1&timezone=auto";
        JSONObject root = new JSONObject(httpGet(url));
        JSONObject c = root.getJSONObject("current");
        Data d = new Data();
        d.location = name;
        d.temperature = c.getDouble("temperature_2m");
        d.feelsLike = c.getDouble("apparent_temperature");
        d.weatherCode = c.getInt("weather_code");
        d.windSpeed = c.getDouble("wind_speed_10m");
        return d;
    }

    public static double[] geocode(String city) throws Exception {
        String url = "https://geocoding-api.open-meteo.com/v1/search?name="
                + URLEncoder.encode(city, "UTF-8") + "&count=1&language=de&format=json";
        JSONObject root = new JSONObject(httpGet(url));
        JSONArray results = root.optJSONArray("results");
        if (results == null || results.length() == 0) {
            throw new Exception("Ort nicht gefunden");
        }
        JSONObject r = results.getJSONObject(0);
        return new double[]{r.getDouble("latitude"), r.getDouble("longitude")};
    }

    public static String httpGet(String urlString) throws Exception {
        HttpURLConnection conn = (HttpURLConnection) new URL(urlString).openConnection();
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);
        conn.setRequestMethod("GET");
        if (conn.getResponseCode() != 200) {
            throw new Exception("HTTP " + conn.getResponseCode());
        }
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        reader.close();
        conn.disconnect();
        return sb.toString();
    }

    public static String textForCode(int code) {
        switch (code) {
            case 0: return "Klar";
            case 1: return "Überwiegend klar";
            case 2: return "Leicht bewölkt";
            case 3: return "Bedeckt";
            case 45:
            case 48: return "Nebel";
            case 51:
            case 53:
            case 55: return "Nieselregen";
            case 56:
            case 57: return "Gefrierender Nieselregen";
            case 61: return "Leichter Regen";
            case 63:
            case 65: return "Regen";
            case 66:
            case 67: return "Gefrierender Regen";
            case 71:
            case 73:
            case 75: return "Schneefall";
            case 77: return "Schneegriesel";
            case 80:
            case 81:
            case 82: return "Regenschauer";
            case 85:
            case 86: return "Schneeschauer";
            case 95:
            case 96:
            case 99: return "Gewitter";
            default: return "Unbekannt";
        }
    }

    public static String iconForCode(int code) {
        if (code == 0) return "☀️";
        if (code == 1 || code == 2) return "🌤️";
        if (code == 3) return "☁️";
        if (code == 45 || code == 48) return "🌫️";
        if (code >= 51 && code <= 57) return "🌦️";
        if (code >= 61 && code <= 67) return "🌧️";
        if (code >= 71 && code <= 77) return "🌨️";
        if (code >= 80 && code <= 82) return "🌧️";
        if (code == 85 || code == 86) return "🌨️";
        if (code >= 95) return "⛈️";
        return "🌡️";
    }
}
