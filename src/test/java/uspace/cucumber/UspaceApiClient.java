package uspace.cucumber;

import io.restassured.http.ContentType;
import io.restassured.response.Response;
import uspace.UspaceMain;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class UspaceApiClient {

	private static final String ACCOUNTS_PATH = "/accounts";
	private static final String VALID_BOOKING_DATE_TIME = "2084-04-08T12:30";
	private static final String ANY_CABIN_TYPE = "SUITE";

	private UspaceApiClient() {
	}

	public static Response createAccount(String username, String homePlanetName) {
		Map<String, String> body = Map.of("username", username, "homePlanetName", homePlanetName);
		return given().contentType(ContentType.JSON).body(body).when().post(ACCOUNTS_PATH);
	}

	public static Response getAccount(String username) {
		return given().when().get(ACCOUNTS_PATH + "/" + username);
	}

	public static Response deleteAccount(String username) {
		return given().when().delete(ACCOUNTS_PATH + "/" + username);
	}

	public static Response bookDefaultCruise(String username, List<Map<String, String>> travelers) {
		Map<String, Object> body = Map.of("accountUsername", username, "cabinType", ANY_CABIN_TYPE, "bookingDateTime",
				VALID_BOOKING_DATE_TIME, "travelers", travelers);
		return given().contentType(ContentType.JSON).body(body).when().post(bookingsPath(UspaceMain.DEFAULT_CRUISE_ID));
	}

	public static Response getBooking(String bookingId) {
		return given().when().get(bookingsPath(UspaceMain.DEFAULT_CRUISE_ID) + "/" + bookingId);
	}

	public static Response bookSport(String cruiseId, String bookingId, String travelerId, Map<String, ?> body) {
		String path = bookingsPath(cruiseId) + "/" + bookingId + "/travelers/" + travelerId + "/sports";
		return given().contentType(ContentType.JSON).body(body).when().post(path);
	}

	public static Response bookZeroGravityExperience(String cruiseId, String bookingId, String travelerId,
			Map<String, ?> body) {
		String path = bookingsPath(cruiseId) + "/" + bookingId + "/travelers/" + travelerId + "/zeroGravityExperiences";
		return given().contentType(ContentType.JSON).body(body).when().post(path);
	}

	private static String bookingsPath(String cruiseId) {
		return "/cruises/" + cruiseId + "/bookings";
	}
}
