import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Locale;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Simple servlet that analyzes a wellness check-in and responds with JSON.
 */
@WebServlet(name = "MindfulMinuteServlet", urlPatterns = "/analyze")
public class MindfulMinuteServlet extends HttpServlet {
    private final Random random = new Random();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String payload = readBody(req);
        String mood = extractString(payload, "mood", "calm");
        int energy = (int) Math.round(extractNumber(payload, "energy", 5));
        int stress = (int) Math.round(extractNumber(payload, "stress", 5));
        double sleep = extractNumber(payload, "sleepHours", 7);
        boolean completedYesterday = extractBoolean(payload, "completedYesterday", false);

        String advice = generateAdvice(mood, stress, energy, sleep, completedYesterday);
        String quote = pickQuote(mood);
        int score = calculateScore(mood, energy, stress, sleep, completedYesterday);
        String prediction = getPrediction(mood, stress, energy, sleep);

        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        PrintWriter writer = resp.getWriter();
        writer.write(String.format(Locale.US,
                "{\"advice\":\"%s\",\"quote\":\"%s\",\"score\":%d,\"prediction\":\"%s\",\"mood\":\"%s\"}",
                escape(advice), escape(quote), score, escape(prediction), escape(mood)));
        writer.flush();
    }

    private String generateAdvice(String mood, int stress, int energy, double sleep, boolean completed) {
        if (stress >= 8) {
            return "Try 60 seconds of box breathing and keep shoulders loose.";
        }
        if (stress >= 6 && energy <= 4) {
            return "Play a calming playlist and stretch your neck slowly.";
        }
        if (sleep < 5) {
            return "Schedule a wind-down ritual tonight: dim lights, light reading.";
        }
        if (energy >= 8 && "happy".equals(mood)) {
            return "Channel the momentum into a short power walk or dance break.";
        }
        if ("stressed".equals(mood)) {
            return "Write down three worries, then list one action for each.";
        }
        if ("sad".equals(mood)) {
            return "Send a kind message to someone—connection boosts mood.";
        }
        if ("tired".equals(mood)) {
            return "Try legs-up-the-wall pose for two minutes to refresh.";
        }
        if (!completed) {
            return "Plan a micro-win for today and block five minutes on your calendar.";
        }
        if (energy <= 3) {
            return "Sip warm tea mindfully—focus on the warmth and aroma.";
        }
        return "Step outside, notice three colors in nature, and take deep breaths.";
    }

    private String pickQuote(String mood) {
        switch (mood) {
            case "happy":
                return randomQuote(
                        "Joy multiplies when shared.",
                        "Keep the light on—you inspire others.");
            case "calm":
                return randomQuote(
                        "Still water lets you see the sky clearly.",
                        "Quiet minds hear the gentle answers.");
            case "sad":
                return randomQuote(
                        "Heavy feelings are invitations to slow down.",
                        "You can move gently and still move forward.");
            case "tired":
                return randomQuote(
                        "Rest is productive; treat it like a meeting.",
                        "Even dim light is still light.");
            case "stressed":
                return randomQuote(
                        "Tension is your body asking for kindness.",
                        "You can surf this wave one breath at a time.");
            default:
                return "Tiny mindful minutes add up.";
        }
    }

    private int calculateScore(String mood, int energy, int stress, double sleep, boolean completed) {
        int score = 20;
        score += sleep >= 7 ? 25 : sleep >= 5 ? 15 : 5;
        score += stress <= 3 ? 20 : stress <= 6 ? 10 : 0;
        score += energy >= 7 ? 15 : energy >= 4 ? 10 : 5;
        score += moodScore(mood);
        if (completed) {
            score += 10;
        }
        return Math.min(score, 100);
    }

    private int moodScore(String mood) {
        switch (mood) {
            case "happy":
            case "calm":
                return 20;
            case "tired":
                return 10;
            case "sad":
            case "stressed":
                return 5;
            default:
                return 10;
        }
    }

    private String getPrediction(String mood, int stress, int energy, double sleep) {
        if (stress >= 7) {
            return "Tomorrow focus on rest-heavy scheduling and lighter tasks.";
        }
        if (sleep < 6) {
            return "Plan an early bedtime for deeper recovery tomorrow.";
        }
        if (energy >= 7 && "happy".equals(mood)) {
            return "Ride the motivation—schedule a growth task tomorrow.";
        }
        if ("sad".equals(mood) || "tired".equals(mood)) {
            return "Block a self-care pocket: stretch, read, or connect with a friend.";
        }
        return "Keep stacking mindful minutes; tomorrow stays steady.";
    }

    private String randomQuote(String first, String second) {
        return random.nextBoolean() ? first : second;
    }

    private String readBody(HttpServletRequest request) throws IOException {
        StringBuilder builder = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
        }
        return builder.toString();
    }

    private String extractString(String json, String key, String defaultValue) {
        Pattern pattern = Pattern.compile("\\\"" + key + "\\\"\\s*:\\s*\\\"(.*?)\\\"");
        Matcher matcher = pattern.matcher(json);
        return matcher.find() ? matcher.group(1).toLowerCase(Locale.ROOT) : defaultValue;
    }

    private double extractNumber(String json, String key, double defaultValue) {
        Pattern pattern = Pattern.compile("\\\"" + key + "\\\"\\s*:\\s*([0-9]+(?:\\.[0-9]+)?)");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            try {
                return Double.parseDouble(matcher.group(1));
            } catch (NumberFormatException ex) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    private boolean extractBoolean(String json, String key, boolean defaultValue) {
        Pattern pattern = Pattern.compile("\\\"" + key + "\\\"\\s*:\\s*(true|false)");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return Boolean.parseBoolean(matcher.group(1));
        }
        return defaultValue;
    }

    private String escape(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
