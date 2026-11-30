package uspace.cucumber.zeroGravityExperience;

import io.cucumber.java.fr.Et;
import io.cucumber.java.fr.Quand;
import io.cucumber.java.fr.Étantdonné;
import io.restassured.response.Response;
import uspace.UspaceMain;
import uspace.cucumber.ScenarioContext;
import uspace.cucumber.UspaceApiClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ZeroGravityExperienceStepDefinitions {

	private static final String ACCOUNT_USERNAME = "zero-g-account";
	private static final String ANY_HOME_PLANET = "Mars";
	private static final String NON_EXISTING_ID = "NON_EXISTING_ID";
	private static final String FILLER_CATEGORY = "ADULT";
	private static final String VALID_EXPERIENCE_DATE_TIME = "2085-01-20T10:00";

	private int bookingCounter = 0;

	@Étantdonné("une réservation pour la croisière avec les voyageurs:")
	public void uneReservationAvecLesVoyageurs(List<Map<String, String>> travelers) {
		List<Map<String, String>> travelerBodies = travelers.stream()
				.map(row -> Map.of("name", row.get("nom"), "category", row.get("catégorie"))).toList();
		createBookingWithTravelers(travelerBodies);
	}

	@Étantdonné("l'expérience zéro gravité de la croisière est complète")
	public void lExperienceZeroGraviteEstComplete() {
		List<Map<String, String>> fillers = new ArrayList<>();
		for (int i = 0; i < UspaceMain.DEFAULT_ZERO_GRAVITY_EXPERIENCE_CAPACITY; i++) {
			fillers.add(Map.of("name", "Remplisseur " + i, "category", FILLER_CATEGORY));
		}
		createBookingWithTravelers(fillers);

		fillers.forEach(filler -> assertEquals(200,
				bookExperience(filler.get("name"), VALID_EXPERIENCE_DATE_TIME).statusCode()));
	}

	@Et("le voyageur {string} a réservé une expérience zéro gravité")
	public void leVoyageurAReserveUneExperience(String travelerName) {
		assertEquals(200, bookExperience(travelerName, VALID_EXPERIENCE_DATE_TIME).statusCode());
	}

	@Quand("le voyageur {string} réserve une expérience zéro gravité")
	public void leVoyageurReserveUneExperience(String travelerName) {
		ScenarioContext.setLastResponse(bookExperience(travelerName, VALID_EXPERIENCE_DATE_TIME));
	}

	@Quand("le voyageur {string} réserve une expérience zéro gravité pour le {string}")
	public void leVoyageurReserveUneExperiencePourLe(String travelerName, String experienceBookingDateTime) {
		ScenarioContext.setLastResponse(bookExperience(travelerName, experienceBookingDateTime));
	}

	@Quand("le voyageur {string} réserve une expérience zéro gravité avec une réservation inexistante")
	public void leVoyageurReserveAvecUneReservationInexistante(String travelerName) {
		ScenarioContext.setLastResponse(UspaceApiClient.bookZeroGravityExperience(UspaceMain.DEFAULT_CRUISE_ID,
				NON_EXISTING_ID, ScenarioContext.getTravelerId(travelerName), body(VALID_EXPERIENCE_DATE_TIME)));
	}

	@Quand("un voyageur inexistant réserve une expérience zéro gravité dans la réservation")
	public void unVoyageurInexistantReserveUneExperience() {
		ScenarioContext.setLastResponse(UspaceApiClient.bookZeroGravityExperience(UspaceMain.DEFAULT_CRUISE_ID,
				ScenarioContext.getBookingId(), NON_EXISTING_ID, body(VALID_EXPERIENCE_DATE_TIME)));
	}

	private Response bookExperience(String travelerName, String experienceBookingDateTime) {
		return UspaceApiClient.bookZeroGravityExperience(UspaceMain.DEFAULT_CRUISE_ID, ScenarioContext.getBookingId(),
				ScenarioContext.getTravelerId(travelerName), body(experienceBookingDateTime));
	}

	private Map<String, String> body(String experienceBookingDateTime) {
		return Map.of("experienceBookingDateTime", experienceBookingDateTime);
	}

	private void createBookingWithTravelers(List<Map<String, String>> travelerBodies) {
		String username = ScenarioContext.uniqueUsername(ACCOUNT_USERNAME + "-" + bookingCounter++);
		assertEquals(201, UspaceApiClient.createAccount(username, ANY_HOME_PLANET).statusCode());

		Response bookingResponse = UspaceApiClient.bookDefaultCruise(username, travelerBodies);
		assertEquals(201, bookingResponse.statusCode());

		String bookingId = extractBookingId(bookingResponse);
		ScenarioContext.setBookingId(bookingId);
		rememberTravelerIds(bookingId);
	}

	private void rememberTravelerIds(String bookingId) {
		Response booking = UspaceApiClient.getBooking(bookingId);
		List<Map<String, Object>> travelers = booking.jsonPath().getList("travelers");
		travelers.forEach(traveler -> ScenarioContext.setTravelerId((String) traveler.get("name"),
				(String) traveler.get("id")));
	}

	private String extractBookingId(Response bookingResponse) {
		String location = bookingResponse.header("Location");
		return location.substring(location.lastIndexOf('/') + 1);
	}
}
