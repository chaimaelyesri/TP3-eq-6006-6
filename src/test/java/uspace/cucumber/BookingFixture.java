package uspace.cucumber;

import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public final class BookingFixture {

	private static final String ANY_HOME_PLANET = "Mars";

	private BookingFixture() {
	}

	// Crée un compte et une réservation pour la croisière par défaut avec les voyageurs donnés,
	// puis mémorise l'id de la réservation et les ids des voyageurs dans le ScenarioContext.
	public static void createBookingForDefaultCruise(String accountName, List<Map<String, String>> travelers) {
		String username = ScenarioContext.uniqueUsername(accountName);
		assertEquals(201, UspaceApiClient.createAccount(username, ANY_HOME_PLANET).statusCode());

		Response bookingResponse = UspaceApiClient.bookDefaultCruise(username, travelers);
		assertEquals(201, bookingResponse.statusCode());

		String bookingId = extractBookingId(bookingResponse);
		ScenarioContext.setBookingId(bookingId);
		rememberTravelerIds(bookingId);
	}

	private static void rememberTravelerIds(String bookingId) {
		Response booking = UspaceApiClient.getBooking(bookingId);
		List<Map<String, Object>> travelers = booking.jsonPath().getList("travelers");
		travelers.forEach(traveler -> ScenarioContext.setTravelerId((String) traveler.get("name"),
				(String) traveler.get("id")));
	}

	private static String extractBookingId(Response bookingResponse) {
		String location = bookingResponse.header("Location");
		return location.substring(location.lastIndexOf('/') + 1);
	}
}
