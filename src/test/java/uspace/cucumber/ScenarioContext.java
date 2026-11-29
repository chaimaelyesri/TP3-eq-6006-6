package uspace.cucumber;

import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ScenarioContext {

	private static Response lastResponse;
	private static final Map<String, String> usernames = new HashMap<>();

	public static void reset() {
		lastResponse = null;
		usernames.clear();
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
}
