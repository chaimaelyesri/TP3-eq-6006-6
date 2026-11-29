package uspace.cucumber.sport;

import io.cucumber.java.fr.Alors;
import io.cucumber.java.fr.Et;
import io.cucumber.java.fr.Quand;
import io.cucumber.java.fr.Étantdonné;
import io.restassured.response.Response;
import uspace.UspaceMain;
import uspace.cucumber.ScenarioContext;
import uspace.cucumber.UspaceApiClient;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class SportStepDefinitions {

	private static final String ACCOUNT_USERNAME = "sport-account";
	private static final String ANY_HOME_PLANET = "Mars";
	private static final String NON_EXISTING_ID = "NON_EXISTING_ID";

	@Étantdonné("une réservation pour la croisière avec le voyageur {string} de catégorie {string}")
	public void uneReservationAvecLeVoyageur(String travelerName, String category) {
		String username = ScenarioContext.uniqueUsername(ACCOUNT_USERNAME);
		assertEquals(201, UspaceApiClient.createAccount(username, ANY_HOME_PLANET).statusCode());

		Response bookingResponse = UspaceApiClient.bookDefaultCruise(username,
				List.of(Map.of("name", travelerName, "category", category)));
		assertEquals(201, bookingResponse.statusCode());

		String bookingId = extractBookingId(bookingResponse);
		ScenarioContext.setBookingId(bookingId);
		rememberTravelerIds(bookingId);
	}

	@Étantdonné("le voyageur {string} a réservé l'activité sportive {string}")
	public void leVoyageurAReserveLActiviteSportive(String travelerName, String sport) {
		assertEquals(200, bookSport(UspaceMain.DEFAULT_CRUISE_ID, ScenarioContext.getBookingId(),
				ScenarioContext.getTravelerId(travelerName), sport).statusCode());
	}

	@Quand("le voyageur {string} réserve l'activité sportive {string}")
	public void leVoyageurReserveLActiviteSportive(String travelerName, String sport) {
		ScenarioContext.setLastResponse(bookSport(UspaceMain.DEFAULT_CRUISE_ID, ScenarioContext.getBookingId(),
				ScenarioContext.getTravelerId(travelerName), sport));
	}

	@Quand("le voyageur {string} réserve une activité sportive sans préciser le sport")
	public void leVoyageurReserveSansPreciserLeSport(String travelerName) {
		ScenarioContext.setLastResponse(UspaceApiClient.bookSport(UspaceMain.DEFAULT_CRUISE_ID,
				ScenarioContext.getBookingId(), ScenarioContext.getTravelerId(travelerName), Map.of()));
	}

	@Quand("le voyageur {string} réserve l'activité sportive {string} sur la croisière {string}")
	public void leVoyageurReserveSurLaCroisiere(String travelerName, String sport, String cruiseId) {
		ScenarioContext.setLastResponse(bookSport(cruiseId, ScenarioContext.getBookingId(),
				ScenarioContext.getTravelerId(travelerName), sport));
	}

	@Quand("le voyageur {string} réserve l'activité sportive {string} avec une réservation inexistante")
	public void leVoyageurReserveAvecUneReservationInexistante(String travelerName, String sport) {
		ScenarioContext.setLastResponse(bookSport(UspaceMain.DEFAULT_CRUISE_ID, NON_EXISTING_ID,
				ScenarioContext.getTravelerId(travelerName), sport));
	}

	@Quand("un voyageur inexistant réserve l'activité sportive {string} dans la réservation")
	public void unVoyageurInexistantReserve(String sport) {
		ScenarioContext.setLastResponse(
				bookSport(UspaceMain.DEFAULT_CRUISE_ID, ScenarioContext.getBookingId(), NON_EXISTING_ID, sport));
	}

	@Alors("le voyageur {string} possède les badges {string}")
	public void leVoyageurPossedeLesBadges(String travelerName, String expectedBadges) {
		List<String> badges = Arrays.stream(expectedBadges.split(",")).map(String::trim).toList();

		assertEquals(badges, getBadges(travelerName));
	}

	@Et("le voyageur {string} ne possède aucun badge")
	public void leVoyageurNePossedeAucunBadge(String travelerName) {
		assertEquals(List.of(), getBadges(travelerName));
	}

	private Response bookSport(String cruiseId, String bookingId, String travelerId, String sport) {
		return UspaceApiClient.bookSport(cruiseId, bookingId, travelerId, Map.of("sport", sport));
	}

	private List<String> getBadges(String travelerName) {
		Response booking = UspaceApiClient.getBooking(ScenarioContext.getBookingId());
		assertEquals(200, booking.statusCode());
		String travelerId = ScenarioContext.getTravelerId(travelerName);
		return booking.jsonPath().getList("travelers.find { it.id == '" + travelerId + "' }.badges", String.class);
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
