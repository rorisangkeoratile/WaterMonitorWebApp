package za.ac.tut.web;

import java.io.OutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.Base64;

public class RecoveryEmailService {

    public boolean isConfigured() {
        return getConfig("BREVO_API_KEY") != null
                && getConfig("BREVO_FROM_EMAIL") != null;
    }

    public void sendEmail(String toEmail, String toName, String subject, String message) throws Exception {
        sendEmailWithAttachment(toEmail, toName, subject, message, null, null, null);
    }

    public void sendEmailWithAttachment(String toEmail, String toName, String subject, String message,
            String attachmentName, String attachmentContentType, byte[] attachmentContent) throws Exception {
        if (!isConfigured()) {
            System.out.println("DEV EMAIL to " + toEmail + " [" + subject + "]: " + message);
            if (attachmentContent != null) {
                System.out.println("DEV EMAIL attachment " + attachmentName + " (" + attachmentContent.length + " bytes)");
            }
            return;
        }

        String fromEmail = getConfig("BREVO_FROM_EMAIL");
        String fromName = getConfig("BREVO_FROM_NAME");
        if (fromName == null) {
            fromName = "Water Monitor";
        }

        String json = "{"
                + "\"sender\":{\"name\":\"" + jsonEscape(fromName) + "\",\"email\":\"" + jsonEscape(fromEmail) + "\"},"
                + "\"to\":[{\"email\":\"" + jsonEscape(toEmail) + "\",\"name\":\"" + jsonEscape(toName) + "\"}],"
                + "\"subject\":\"" + jsonEscape(subject) + "\","
                + "\"textContent\":\"" + jsonEscape(message) + "\""
                + attachmentJson(attachmentName, attachmentContentType, attachmentContent)
                + "}";

        HttpURLConnection connection = (HttpURLConnection) URI.create("https://api.brevo.com/v3/smtp/email").toURL().openConnection();
        connection.setRequestMethod("POST");
        connection.setDoOutput(true);
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(30000);
        connection.setRequestProperty("accept", "application/json");
        connection.setRequestProperty("api-key", getConfig("BREVO_API_KEY"));
        connection.setRequestProperty("content-type", "application/json");

        try (OutputStream outputStream = connection.getOutputStream()) {
            outputStream.write(json.getBytes("UTF-8"));
        }

        int responseCode = connection.getResponseCode();
        if (responseCode < 200 || responseCode >= 300) {
            throw new RuntimeException("Brevo returned HTTP " + responseCode + ": " + readResponse(connection));
        }
    }

    private String attachmentJson(String attachmentName, String attachmentContentType, byte[] attachmentContent) {
        if (attachmentContent == null || attachmentContent.length == 0
                || attachmentName == null || attachmentName.trim().isEmpty()) {
            return "";
        }

        String contentType = attachmentContentType != null && !attachmentContentType.trim().isEmpty()
                ? attachmentContentType.trim()
                : "application/octet-stream";
        String encoded = Base64.getEncoder().encodeToString(attachmentContent);
        return ",\"attachment\":[{\"name\":\"" + jsonEscape(attachmentName)
                + "\",\"content\":\"" + encoded
                + "\",\"contentType\":\"" + jsonEscape(contentType) + "\"}]";
    }

    private String getConfig(String name) {
        String value = System.getProperty(name);
        if (value == null || value.trim().isEmpty()) {
            value = System.getenv(name);
        }
        return value != null && !value.trim().isEmpty() ? value.trim() : null;
    }

    private String readResponse(HttpURLConnection connection) {
        try {
            InputStream stream = connection.getErrorStream();
            if (stream == null) {
                stream = connection.getInputStream();
            }
            if (stream == null) {
                return "No response body";
            }

            byte[] buffer = new byte[4096];
            int length = stream.read(buffer);
            if (length <= 0) {
                return "No response body";
            }
            return new String(buffer, 0, length, "UTF-8");
        } catch (Exception e) {
            return e.getMessage();
        }
    }

    private String jsonEscape(String value) {
        if (value == null) {
            return "";
        }

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }
}
