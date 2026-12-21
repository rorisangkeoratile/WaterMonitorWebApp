package za.ac.tut.web;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URLEncoder;
import java.util.Base64;

public class RecoverySmsService {

    public boolean isConfigured() {
        return getConfig("TWILIO_ACCOUNT_SID") != null
                && getConfig("TWILIO_AUTH_TOKEN") != null
                && getConfig("TWILIO_FROM_NUMBER") != null;
    }

    public void sendSms(String toNumber, String message) throws Exception {
        if (!isConfigured()) {
            System.out.println("DEV SMS to " + toNumber + ": " + message);
            return;
        }

        String accountSid = getConfig("TWILIO_ACCOUNT_SID");
        String authToken = getConfig("TWILIO_AUTH_TOKEN");
        String fromNumber = getConfig("TWILIO_FROM_NUMBER");
        String endpoint = "https://api.twilio.com/2010-04-01/Accounts/" + accountSid + "/Messages.json";

        String body = "To=" + encode(toNumber)
                + "&From=" + encode(fromNumber)
                + "&Body=" + encode(message);

        HttpURLConnection connection = (HttpURLConnection) URI.create(endpoint).toURL().openConnection();
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        String auth = accountSid + ":" + authToken;
        String encodedAuth = Base64.getEncoder().encodeToString(auth.getBytes("UTF-8"));
        connection.setRequestProperty("Authorization", "Basic " + encodedAuth);
        connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

        try (OutputStream outputStream = connection.getOutputStream()) {
            outputStream.write(body.getBytes("UTF-8"));
        }

        int responseCode = connection.getResponseCode();
        if (responseCode < 200 || responseCode >= 300) {
            throw new RuntimeException("SMS provider returned HTTP " + responseCode);
        }
    }

    private String getConfig(String name) {
        String value = System.getProperty(name);
        if (value == null || value.trim().isEmpty()) {
            value = System.getenv(name);
        }
        return value != null && !value.trim().isEmpty() ? value.trim() : null;
    }

    private String encode(String value) throws Exception {
        return URLEncoder.encode(value, "UTF-8");
    }
}
