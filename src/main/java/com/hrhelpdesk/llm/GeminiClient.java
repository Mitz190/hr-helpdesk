package com.hrhelpdesk.llm;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.hrhelpdesk.util.IOUtil;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;

/** Calls Gemini's REST API with plain HTTP so you can see exactly what goes over the wire. */
public class GeminiClient implements LlmClient {

    private static final String BASE = "https://generativelanguage.googleapis.com/v1beta/models/";
    private static final int MAX_ATTEMPTS = 3;
    private static final String FALLBACK = "I couldn't produce an answer to that. Could you rephrase it?";

    private final String apiKey = env("GEMINI_API_KEY", "");
    private final String model = env("GEMINI_MODEL", "gemini-3.5-flash");

    private static class Response {
        int status;
        String body;
    }

    @Override
    public String chat(String systemPrompt, List<ChatMessage> messages) throws LlmException {
        if (apiKey.isEmpty()) throw new LlmException("GEMINI_API_KEY is not set");

        String body = buildBody(systemPrompt, messages);
        LlmException last = new LlmException("Unknown error calling Gemini");

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                Response r = post(body);
                if (r.status == 200) return parseReply(r.body);

                String detail = "Gemini returned HTTP " + r.status + ": " + shorten(r.body);
                if (r.status == 429 || r.status >= 500) { // rate limit or temporary server trouble: retry
                    last = new LlmException(detail);
                    sleep(attempt * 1500L);
                    continue;
                }
                throw new LlmException(detail); // 400/401/403/404: retrying won't help
            } catch (IOException e) {
                last = new LlmException("Network error calling Gemini: " + e.getMessage());
                sleep(attempt * 1500L);
            }
        }
        throw last;
    }

    private Response post(String json) throws IOException {
        URL url = new URL(BASE + model + ":generateContent");
        HttpURLConnection c = (HttpURLConnection) url.openConnection();
        c.setRequestMethod("POST");
        c.setConnectTimeout(10000);
        c.setReadTimeout(30000);
        c.setDoOutput(true);
        c.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        c.setRequestProperty("x-goog-api-key", apiKey); // header, so the key never appears in URLs or logs
        try (OutputStream os = c.getOutputStream()) {
            os.write(json.getBytes(StandardCharsets.UTF_8));
        }
        Response r = new Response();
        r.status = c.getResponseCode();
        InputStream in = r.status >= 400 ? c.getErrorStream() : c.getInputStream();
        r.body = (in == null) ? "" : IOUtil.readAll(in);
        c.disconnect();
        return r;
    }

    private String buildBody(String systemPrompt, List<ChatMessage> messages) {
        JsonObject root = new JsonObject();

        JsonObject sys = new JsonObject();
        JsonArray sysParts = new JsonArray();
        sysParts.add(textPart(systemPrompt));
        sys.add("parts", sysParts);
        root.add("system_instruction", sys);

        JsonArray contents = new JsonArray();
        for (ChatMessage m : messages) {
            JsonObject c = new JsonObject();
            c.addProperty("role", m.getRole());
            JsonArray parts = new JsonArray();
            parts.add(textPart(m.getText()));
            c.add("parts", parts);
            contents.add(c);
        }
        root.add("contents", contents);

        JsonObject gen = new JsonObject();
        gen.addProperty("temperature", 0.3);       // low = factual and consistent
        gen.addProperty("maxOutputTokens", 1024);  // generous: some models count "thinking" tokens here too
        root.add("generationConfig", gen);

        return root.toString();
    }

    private JsonObject textPart(String text) {
        JsonObject p = new JsonObject();
        p.addProperty("text", text);
        return p;
    }

    private String parseReply(String raw) throws LlmException {
        try {
            JsonObject root = JsonParser.parseString(raw).getAsJsonObject();
            JsonArray candidates = root.getAsJsonArray("candidates");
            if (candidates == null || candidates.size() == 0) return FALLBACK; // e.g. blocked by safety filters

            JsonObject content = candidates.get(0).getAsJsonObject().getAsJsonObject("content");
            if (content == null || !content.has("parts")) return FALLBACK;

            StringBuilder sb = new StringBuilder();
            for (JsonElement p : content.getAsJsonArray("parts")) {
                JsonObject po = p.getAsJsonObject();
                if (po.has("thought") && po.get("thought").getAsBoolean()) continue; // skip reasoning parts
                if (po.has("text")) sb.append(po.get("text").getAsString());
            }
            String out = sb.toString().trim();
            return out.isEmpty() ? FALLBACK : out;
        } catch (RuntimeException e) {
            throw new LlmException("Could not parse Gemini response: " + shorten(raw));
        }
    }

    private static String shorten(String s) {
        if (s == null) return "";
        String t = s.replaceAll("\\s+", " ").trim();
        return t.length() > 300 ? t.substring(0, 300) + "..." : t;
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static String env(String key, String fallback) {
        String v = System.getenv(key);
        return (v == null || v.trim().isEmpty()) ? fallback : v.trim();
    }
}