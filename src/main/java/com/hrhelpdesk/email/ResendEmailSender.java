package com.hrhelpdesk.email;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.hrhelpdesk.util.Env;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Sends email through Resend's HTTPS API (port 443), which works on Render's free plan.
 * SMTP ports are blocked there.
 *
 * Env vars: RESEND_API_KEY (required), MAIL_FROM (optional).
 * Without a verified domain, Resend's test sender can only email your own account address.
 */
public class ResendEmailSender implements EmailSender {

    private static final String ENDPOINT = "https://api.resend.com/emails";
    private static final String TEST_SENDER = "HR Helpdesk <onboarding@resend.dev>";

    @Override
    public void send(String to, String subject, String textBody) throws IOException {
        String apiKey = Env.get("RESEND_API_KEY", "");
        if (apiKey.isEmpty()) {
            throw new IOException("RESEND_API_KEY is not set");
        }

        JsonObject json = new JsonObject();
        json.addProperty("from", Env.get("MAIL_FROM", TEST_SENDER));
        JsonArray recipients = new JsonArray();
        recipients.add(to);
        json.add("to", recipients);
        json.addProperty("subject", subject);
        json.addProperty("text", textBody);

        HttpURLConnection conn = (HttpURLConnection) new URL(ENDPOINT).openConnection();
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(20000);
        conn.setDoOutput(true);
        conn.setRequestProperty("Authorization", "Bearer " + apiKey);
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        conn.setRequestProperty("User-Agent", "hr-helpdesk/1.0");

        try (OutputStream out = conn.getOutputStream()) {
            out.write(json.toString().getBytes(StandardCharsets.UTF_8));
        }

        int status = conn.getResponseCode();
        String body = read(status >= 400 ? conn.getErrorStream() : conn.getInputStream());
        if (status < 200 || status >= 300) {
            String shortBody = body.length() > 300 ? body.substring(0, 300) : body;
            throw new IOException("Resend returned HTTP " + status + ": " + shortBody);
        }
    }

    private static String read(InputStream in) throws IOException {
        if (in == null) {
            return "";
        }
        try (InputStream is = in) {
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            byte[] chunk = new byte[2048];
            int n;
            while ((n = is.read(chunk)) != -1) {
                buf.write(chunk, 0, n);
            }
            return new String(buf.toByteArray(), StandardCharsets.UTF_8);
        }
    }
}