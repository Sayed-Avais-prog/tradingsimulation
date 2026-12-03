package gui;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads the latest quote and one month of daily closes from Yahoo Finance. */
public class YahooFinanceClient {
    private static final Pattern PRICE = Pattern.compile("\\\"regularMarketPrice\\\"\\s*:\\s*([0-9]+(?:\\.[0-9]+)?)");
    private static final Pattern CLOSES = Pattern.compile("\\\"close\\\"\\s*:\\s*\\[([^\\]]*)\\]");
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .build();

    public Quote fetchQuote(String symbol) throws IOException, InterruptedException {
        String encodedSymbol = URLEncoder.encode(symbol, StandardCharsets.UTF_8);
        URI uri = URI.create("https://query1.finance.yahoo.com/v8/finance/chart/"
                + encodedSymbol + "?range=1mo&interval=1d");
        HttpRequest request = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(12))
                .header("User-Agent", "Mozilla/5.0 BullRun/1.0")
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Yahoo Finance returned HTTP " + response.statusCode());
        }

        Matcher priceMatcher = PRICE.matcher(response.body());
        if (!priceMatcher.find()) {
            throw new IOException("No quote was returned for " + symbol + ". Check the symbol or try again later.");
        }
        double currentPrice = Double.parseDouble(priceMatcher.group(1));
        if (!(currentPrice > 0) || Double.isInfinite(currentPrice) || Double.isNaN(currentPrice)) {
            throw new IOException("Yahoo Finance returned an invalid price for " + symbol + ".");
        }

        ArrayList<Double> closes = new ArrayList<>();
        Matcher closesMatcher = CLOSES.matcher(response.body());
        if (closesMatcher.find()) {
            for (String item : closesMatcher.group(1).split(",")) {
                String value = item.trim();
                if (!value.isEmpty() && !"null".equals(value)) {
                    try {
                        double close = Double.parseDouble(value);
                        if (close > 0 && !Double.isInfinite(close) && !Double.isNaN(close)) {
                            closes.add(close);
                        }
                    } catch (NumberFormatException ignored) {
                        // Skip malformed historical values while keeping the latest quote.
                    }
                }
            }
        }
        if (closes.isEmpty() || Math.abs(closes.get(closes.size() - 1) - currentPrice) >= 0.01) {
            closes.add(currentPrice);
        }
        return new Quote(symbol, currentPrice, closes);
    }

    public static final class Quote {
        private final String symbol;
        private final double price;
        private final List<Double> closes;

        public Quote(String symbol, double price, List<Double> closes) {
            this.symbol = symbol;
            this.price = price;
            this.closes = Collections.unmodifiableList(new ArrayList<>(closes));
        }

        public String getSymbol() {
            return symbol;
        }

        public double getPrice() {
            return price;
        }

        public List<Double> getCloses() {
            return closes;
        }
    }
}