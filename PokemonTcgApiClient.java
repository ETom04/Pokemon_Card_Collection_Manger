import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Looks up prices on the pokemontcg.io REST API (https://pokemontcg.io).
// Works without a key (about 30 requests/minute); set POKEMONTCG_IO_API_KEY for higher limits

public class PokemonTcgApiClient implements PriceService {
    private static final String BASE_URL = "https://api.pokemontcg.io/v2/cards";

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final String apiKey = System.getenv("POKEMONTCG_IO_API_KEY");
    private long lastRequestMs = 0;

    public double fetchMarketPrice(Card card) throws PriceLookupException {
	throttle();
	HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(buildUrl(card))).timeout(Duration.ofSeconds(15)).GET();
	if (apiKey != null && !apiKey.isBlank()) {
	    builder.header("X-Api-Key", apiKey);
	}

	try {
	    HttpResponse<String> response = http.send(builder.build(), HttpResponse.BodyHandlers.ofString());
	    if (response.statusCode() != 200) {
		throw new PriceLookupException("API returned HTTP " + response.statusCode());
	    }
	    return parseMarketPrice(response.body());
	} catch (IOException e) {
	    throw new PriceLookupException("Network error: " + e.getMessage(), e);
	} catch (InterruptedException e) {
	    Thread.currentThread().interrupt();
	    throw new PriceLookupException("Request interrupted", e);
	}
    }

    // Without a key the API allows ~30 requests/minute, so wait about 2 seconds between calls.

    private void throttle() {
      if (apiKey != null && !apiKey.isBlank()) return;
      long wait = 2100 - (System.currentTimeMillis() - lastRequestMs);
      if (wait > 0 ) {
	  try {
	      Thread.sleep(wait);
	  } catch (InterruptedException e) {
	      Thread.currentThread().interrupt();
	  }
      }
      lastRequestMs = System.currentTimeMillis();
    }
    

    static String buildUrl(Card card) {
	String number = card.getCardNumber().split("/")[0].trim(); // 125/192 -> 125
	String query = "name:\"" + clean(card.getName()) + "\" set.name:\"" + clean(card.getSetName()) + "\" number:" + clean(number);
	return BASE_URL + "?pageSize=1&q=" + URLEncoder.encode(query, StandardCharsets.UTF_8);
    }

    private static String clean(String s) {
	return s.replace("\"", "").trim();
    }

    // Finds the first "market" price inside the "tcgplayer" part of the JSON.

    static double parseMarketPrice(String json) {
	int start = json.indexOf("\"tcgplayer\"");
	if (start == -1) return NOT_FOUND;

	String section = json.substring(start);
	int end = section.indexOf("\"cardmarket\"");
	if (end != -1) section = section.substring(0, end);

	// Regex: the text "market", a colon, then a number like 13.37.
	 Pattern pattern = Pattern.compile("\"market\"\\s*:\\s*([0-9]+\\.?[0-9]*)");
	 Matcher matcher = pattern.matcher(section);
	 if (matcher.find()) {
	     return Double.parseDouble(matcher.group(1));
	 }
	 return NOT_FOUND;
    }
}
