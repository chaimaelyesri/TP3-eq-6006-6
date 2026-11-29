package uspace.cucumber.account;

import io.cucumber.java.fr.Et;
import io.cucumber.java.fr.Quand;
import io.cucumber.java.fr.Étantdonné;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import uspace.UspaceMain;
import uspace.cucumber.ScenarioContext;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class AccountStepDefinitions {

	private static final String ACCOUNTS_PATH = "/accounts";
	private static final String BOOKINGS_PATH = "/cruises/" + UspaceMain.DEFAULT_CRUISE_ID + "/bookings";
	private static final String VALID_BOOKING_DATE_TIME = "2084-04-08T12:30";
	private static final String ANY_CABIN_TYPE = "SUITE";
	private static final String ANY_TRAVELER_CATEGORY = "ADULT";
	private static final String ANY_TRAVELER_NAME = "John Doe";

	@Étantdonné("un compte {string} ayant pour planète d'origine {string}")
	public void unCompteAyantPourPlaneteDOrigine(String username, String homePlanetName) {
		Response response = createAccount(username, homePlanetName);
		assertEquals(201, response.statusCode());
	}

	@Étantdonné("aucun compte {string} n'existe")
	public void aucunCompteNExiste(String username) {
		assertEquals(404, getAccount(username).statusCode());
	}

	@Et("le compte {string} a une réservation pour la croisière")
	public void leCompteAUneReservationPourLaCroisiere(String username) {
		assertEquals(201, bookCruise(username).statusCode());
	}

	@Et("le compte {string} a été supprimé")
	public void leCompteAEteSupprime(String username) {
		assertEquals(200, deleteAccount(username).statusCode());
	}

	@Quand("je supprime le compte {string}")
	public void jeSupprimeLeCompte(String username) {
		ScenarioContext.setLastResponse(deleteAccount(username));
	}

	@Quand("je consulte le compte {string}")
	public void jeConsulteLeCompte(String username) {
		ScenarioContext.setLastResponse(getAccount(username));
	}

	@Quand("je réserve la croisière avec le compte {string}")
	public void jeReserveLaCroisiereAvecLeCompte(String username) {
		ScenarioContext.setLastResponse(bookCruise(username));
	}

	@Et("le compte {string} existe toujours")
	public void leCompteExisteToujours(String username) {
		assertEquals(200, getAccount(username).statusCode());
	}

	private Response createAccount(String username, String homePlanetName) {
		Map<String, String> body = Map.of("username", ScenarioContext.uniqueUsername(username), "homePlanetName",
				homePlanetName);
		return given().contentType(ContentType.JSON).body(body).when().post(ACCOUNTS_PATH);
	}

	private Response getAccount(String username) {
		return given().when().get(accountPath(username));
	}

	private Response deleteAccount(String username) {
		return given().when().delete(accountPath(username));
	}

	private Response bookCruise(String username) {
		Map<String, Object> body = Map.of("accountUsername", ScenarioContext.uniqueUsername(username), "cabinType",
				ANY_CABIN_TYPE, "bookingDateTime", VALID_BOOKING_DATE_TIME, "travelers",
				List.of(Map.of("name", ANY_TRAVELER_NAME, "category", ANY_TRAVELER_CATEGORY)));
		return given().contentType(ContentType.JSON).body(body).when().post(BOOKINGS_PATH);
	}

	private String accountPath(String username) {
		return ACCOUNTS_PATH + "/" + ScenarioContext.uniqueUsername(username);
	}
}
