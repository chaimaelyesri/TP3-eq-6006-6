package uspace.cucumber.account;

import io.cucumber.java.fr.Et;
import io.cucumber.java.fr.Quand;
import io.cucumber.java.fr.Étantdonné;
import io.restassured.response.Response;
import uspace.cucumber.ScenarioContext;
import uspace.cucumber.UspaceApiClient;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class AccountStepDefinitions {

	private static final String ANY_TRAVELER_CATEGORY = "ADULT";
	private static final String ANY_TRAVELER_NAME = "John Doe";

	@Étantdonné("un compte {string} ayant pour planète d'origine {string}")
	public void unCompteAyantPourPlaneteDOrigine(String username, String homePlanetName) {
		Response response = UspaceApiClient.createAccount(unique(username), homePlanetName);
		assertEquals(201, response.statusCode());
	}

	@Étantdonné("aucun compte {string} n'existe")
	public void aucunCompteNExiste(String username) {
		assertEquals(404, UspaceApiClient.getAccount(unique(username)).statusCode());
	}

	@Et("le compte {string} a une réservation pour la croisière")
	public void leCompteAUneReservationPourLaCroisiere(String username) {
		assertEquals(201, bookCruise(username).statusCode());
	}

	@Et("le compte {string} a été supprimé")
	public void leCompteAEteSupprime(String username) {
		assertEquals(200, UspaceApiClient.deleteAccount(unique(username)).statusCode());
	}

	@Quand("je supprime le compte {string}")
	public void jeSupprimeLeCompte(String username) {
		ScenarioContext.setLastResponse(UspaceApiClient.deleteAccount(unique(username)));
	}

	@Quand("je consulte le compte {string}")
	public void jeConsulteLeCompte(String username) {
		ScenarioContext.setLastResponse(UspaceApiClient.getAccount(unique(username)));
	}

	@Quand("je réserve la croisière avec le compte {string}")
	public void jeReserveLaCroisiereAvecLeCompte(String username) {
		ScenarioContext.setLastResponse(bookCruise(username));
	}

	@Et("le compte {string} existe toujours")
	public void leCompteExisteToujours(String username) {
		assertEquals(200, UspaceApiClient.getAccount(unique(username)).statusCode());
	}

	private Response bookCruise(String username) {
		return UspaceApiClient.bookDefaultCruise(unique(username),
				List.of(Map.of("name", ANY_TRAVELER_NAME, "category", ANY_TRAVELER_CATEGORY)));
	}

	private String unique(String username) {
		return ScenarioContext.uniqueUsername(username);
	}
}
