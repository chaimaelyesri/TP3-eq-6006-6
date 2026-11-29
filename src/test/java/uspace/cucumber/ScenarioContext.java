package uspace.cucumber;

import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ScenarioContext {

	private static Response lastResponse;
	private static String bookingId;
	private static final Map<String, String> usernames = new HashMap<>();
	private static final Map<String, String> travelerIds = new HashMap<>();

	public static void reset() {
		lastResponse = null;
		bookingId = null;
		usernames.clear();
		travelerIds.clear();
	}

	public static Response getLastResponse() {
		return lastResponse;
	}

	public static void setLastResponse(Response response) {
		lastResponse = response;
	}

	// Les repositories en mémoire sont partagés entre les scénarios :
	// chaque nom d'utilisateur du scénario est rendu unique pour garder les scénarios indépendants.
	public static String uniqueUsername(String scenarioUsername) {
		return usernames.computeIfAbsent(scenarioUsername, name -> name + "-" + UUID.randomUUID());
	}

	public static String getBookingId() {
		return bookingId;
	}

	public static void setBookingId(String newBookingId) {
		bookingId = newBookingId;
	}

	public static String getTravelerId(String travelerName) {
		return travelerIds.get(travelerName);
	}

	public static void setTravelerId(String travelerName, String travelerId) {
		travelerIds.put(travelerName, travelerId);
	}
}
