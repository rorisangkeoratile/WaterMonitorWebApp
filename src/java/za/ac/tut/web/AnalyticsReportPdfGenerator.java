package za.ac.tut.web;

import java.io.ByteArrayOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import za.ac.tut.bl.AnalyticsResult;
import za.ac.tut.entities.History;
import za.ac.tut.entities.Prediction;
import za.ac.tut.entities.Sensor;
import za.ac.tut.entities.Tank;

public class AnalyticsReportPdfGenerator {

    private final SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    public byte[] generate(AnalyticsResult analytics) throws Exception {
        List<String> lines = buildLines(analytics);
        StringBuilder content = new StringBuilder();
        content.append("BT\n/F1 18 Tf\n50 770 Td\n");
        appendText(content, "SmartJojo Water Analytics Report");
        content.append("/F1 10 Tf\n0 -22 Td\n");

        for (String line : lines) {
            appendText(content, line);
            content.append("0 -15 Td\n");
        }
        content.append("ET\n");

        byte[] contentBytes = content.toString().getBytes("ISO-8859-1");
        ByteArrayOutputStream pdf = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();

        write(pdf, "%PDF-1.4\n");
        offsets.add(pdf.size());
        write(pdf, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");
        offsets.add(pdf.size());
        write(pdf, "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");
        offsets.add(pdf.size());
        write(pdf, "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] /Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >>\nendobj\n");
        offsets.add(pdf.size());
        write(pdf, "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>\nendobj\n");
        offsets.add(pdf.size());
        write(pdf, "5 0 obj\n<< /Length " + contentBytes.length + " >>\nstream\n");
        pdf.write(contentBytes);
        write(pdf, "\nendstream\nendobj\n");

        int xrefOffset = pdf.size();
        write(pdf, "xref\n0 6\n0000000000 65535 f \n");
        for (Integer offset : offsets) {
            write(pdf, String.format("%010d 00000 n \n", offset));
        }
        write(pdf, "trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n" + xrefOffset + "\n%%EOF");

        return pdf.toByteArray();
    }

    private List<String> buildLines(AnalyticsResult analytics) {
        List<String> lines = new ArrayList<>();
        Tank tank = analytics != null ? analytics.getTank() : null;
        Sensor reading = analytics != null ? analytics.getLatestReading() : null;
        History history = analytics != null ? analytics.getHistory() : null;
        Prediction prediction = analytics != null ? analytics.getPrediction() : null;

        lines.add("Generated: " + formatDate(new Date()));
        lines.add("");
        lines.add("Tank: " + safe(tank != null ? tank.getTankName() : null));
        lines.add("Location: " + safe(tank != null ? tank.getLocation() : null));
        lines.add("Capacity: " + formatNumber(tank != null ? tank.getCapacity() : null) + " L");
        lines.add("");
        lines.add("Current distance: " + formatNumber(analytics != null ? analytics.getCurrentDistance() : null) + " cm");
        lines.add("Current water level: " + formatNumber(analytics != null ? waterLevelPercent(analytics.getCurrentDistance()) : null) + "%");
        lines.add("Empty distance: " + formatNumber(analytics != null ? analytics.getEmptyDistance() : null) + " cm");
        lines.add("Hourly depletion rate: " + formatNumber(history != null ? history.getHourlyDepletionRate() : null) + " cm/hr");
        lines.add("Estimated time remaining: " + formatNumber(analytics != null ? analytics.getHoursRemaining() : null) + " hours");
        lines.add("Samples used: " + (analytics != null && analytics.getSampleCount() != null ? analytics.getSampleCount() : 0));
        lines.add("");
        lines.add("Latest reading: " + formatDate(reading != null ? reading.getReadingTime() : null));
        lines.add("Latest status: " + safe(reading != null ? reading.getStatus() : null));
        lines.add("Calculated at: " + formatDate(history != null ? history.getCalcDate() : null));
        lines.add("Predicted empty time: " + formatDate(prediction != null ? prediction.getPredictedForTime() : null));
        lines.add("Prediction confidence: " + safe(prediction != null ? prediction.getConfidenceLevel() : null));
        lines.add("");
        lines.add("Message: " + safe(analytics != null ? analytics.getMessage() : null));
        return lines;
    }

    private void appendText(StringBuilder content, String text) {
        content.append("(").append(pdfEscape(text)).append(") Tj\n");
    }

    private String pdfEscape(String value) {
        return safe(value).replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    private String safe(String value) {
        return value != null && !value.trim().isEmpty() ? value : "N/A";
    }

    private String formatDate(Date value) {
        return value != null ? format.format(value) : "N/A";
    }

    private String formatNumber(Double value) {
        return value != null ? String.format(java.util.Locale.US, "%.2f", value) : "N/A";
    }

    private Double waterLevelPercent(Double distance) {
        if (distance == null) {
            return null;
        }
        double percent;
        if (distance <= 20.0) {
            percent = 100;
        } else if (distance <= 30.0) {
            percent = 100 - ((distance - 20.0) / 10.0 * 20.0);
        } else if (distance <= 40.0) {
            percent = 80 - ((distance - 30.0) / 10.0 * 60.0);
        } else if (distance <= 45.0) {
            percent = 20 - ((distance - 40.0) / 5.0 * 15.0);
        } else if (distance <= 55.0) {
            percent = 5 - ((distance - 45.0) / 10.0 * 5.0);
        } else {
            percent = 0;
        }
        if (percent < 0) {
            percent = 0;
        }
        if (percent > 100) {
            percent = 100;
        }
        return percent;
    }

    private void write(ByteArrayOutputStream output, String value) throws Exception {
        output.write(value.getBytes("ISO-8859-1"));
    }
}
