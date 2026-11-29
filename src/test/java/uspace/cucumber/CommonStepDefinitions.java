package uspace.cucumber;

import io.cucumber.java.fr.Alors;
import io.cucumber.java.fr.Et;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CommonStepDefinitions {

	@Alors("la réponse a le statut {int}")
	public void laReponseALeStatut(int expectedStatusCode) {
		assertEquals(expectedStatusCode, ScenarioContext.getLastResponse().statusCode());
	}

	@Et("l'erreur retournée est {string}")
	public void lErreurRetourneeEst(String expectedError) {
		assertEquals(expectedError, ScenarioContext.getLastResponse().jsonPath().getString("error"));
	}
}
