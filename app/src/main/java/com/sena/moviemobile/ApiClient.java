package com.sena.moviemobile;

import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** Cliente HTTP asíncrono cuando lo invoca MainActivity; nunca usar en UI thread. */
public final class ApiClient {
    private volatile String baseUrl;
    private volatile String token = ""; // Sesión solo en memoria; nunca persistir JWT.

    public ApiClient(String baseUrl) { setBaseUrl(baseUrl); }
    public void setBaseUrl(String newUrl) {
        if (!Validation.validUrl(newUrl)) throw new IllegalArgumentException("URL inválida");
        baseUrl = newUrl.trim().replaceAll("/+$", "");
    }
    public String getBaseUrl() { return baseUrl; }
    public void setToken(String value) { token = value == null ? "" : value; }
    public void logout() { token = ""; }
    public boolean authenticated() { return !token.isEmpty(); }

    public JSONObject request(String method, String path, JSONObject body) throws Exception {
        if (!path.startsWith("/api/")) throw new IllegalArgumentException("Ruta no permitida");
        HttpURLConnection c = (HttpURLConnection) new URL(baseUrl + path).openConnection();
        c.setRequestMethod(method);
        c.setConnectTimeout(8000);
        c.setReadTimeout(8000);
        c.setRequestProperty("Accept", "application/json");
        c.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        if (!token.isEmpty()) c.setRequestProperty("Authorization", "Bearer " + token);
        try {
            if (body != null) {
                c.setDoOutput(true);
                try (OutputStream out = c.getOutputStream()) {
                    out.write(body.toString().getBytes(StandardCharsets.UTF_8));
                }
            }
            int code = c.getResponseCode();
            InputStream in = code >= 400 ? c.getErrorStream() : c.getInputStream();
            StringBuilder data = new StringBuilder();
            if (in != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = reader.readLine()) != null) data.append(line);
                }
            }
            JSONObject result = data.length() == 0 ? new JSONObject() : new JSONObject(data.toString());
            if (code < 200 || code >= 300) {
                throw new ApiException(code, result.optString("error", "Error HTTP " + code));
            }
            return result;
        } finally { c.disconnect(); }
    }

    public static final class ApiException extends Exception {
        public final int status;
        public ApiException(int status, String message) { super(message); this.status = status; }
    }
}
