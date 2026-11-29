package uspace.cucumber.hyperdrive;

import io.cucumber.java.fr.Alors;
import io.cucumber.java.fr.Et;
import io.cucumber.java.fr.Quand;
import io.cucumber.java.fr.Étantdonné;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import uspace.UspaceMain;
import uspace.cucumber.ScenarioContext;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class HyperdriveModuleStepDefinitions {

	private static final String VALID_ID = "HY-77-V";
	private static final int VALID_POWER_LEVEL = 85;
	private static final int VALID_ACTIVATION_DAYS = 2;
	private static final String VALID_ACTIVATION_DATE = "2085-01-26";
	private static final Set<String> INTEGER_FIELDS = Set.of("powerLevel", "activationDays");

	@Étantdonné("le module d'hyperpropulsion {string} activé le {string} pendant {int} jour(s) a été ajouté à la croisière")
	public void leModuleAEteAjouteALaCroisiere(String id, String activationDate, int activationDays) {
		Response response = addModule(UspaceMain.DEFAULT_CRUISE_ID,
				moduleBody(id, VALID_POWER_LEVEL, activationDays, activationDate));
		assertEquals(201, response.statusCode());
	}

	@Quand("j'ajoute un module d'hyperpropulsion valide à la croisière")
	public void jAjouteUnModuleValideALaCroisiere() {
		ScenarioContext.setLastResponse(addModule(UspaceMain.DEFAULT_CRUISE_ID, validModuleBody()));
	}

	@Quand("j'ajoute un module d'hyperpropulsion valide à la croisière {string}")
	public void jAjouteUnModuleValideALaCroisiereDonnee(String cruiseId) {
		ScenarioContext.setLastResponse(addModule(cruiseId, validModuleBody()));
	}

	@Quand("j'ajoute à la croisière un module d'hyperpropulsion sans le champ {string}")
	public void jAjouteUnModuleSansLeChamp(String field) {
		Map<String, Object> body = validModuleBody();
		body.remove(field);
		ScenarioContext.setLastResponse(addModule(UspaceMain.DEFAULT_CRUISE_ID, body));
	}

	@Quand("j'ajoute à la croisière un module d'hyperpropulsion dont le champ {string} vaut {string}")
	public void jAjouteUnModuleDontLeChampVaut(String field, String value) {
		Map<String, Object> body = validModuleBody();
		body.put(field, INTEGER_FIELDS.contains(field) ? Integer.parseInt(value) : value);
		ScenarioContext.setLastResponse(addModule(UspaceMain.DEFAULT_CRUISE_ID, body));
	}

	@Quand("j'ajoute à la croisière le module d'hyperpropulsion {string} activé le {string} pendant {int} jour(s)")
	public void jAjouteLeModuleActivePendant(String id, String activationDate, int activationDays) {
		ScenarioContext.setLastResponse(addModule(UspaceMain.DEFAULT_CRUISE_ID,
				moduleBody(id, VALID_POWER_LEVEL, activationDays, activationDate)));
	}

	@Quand("je consulte la croisière")
	public void jeConsulteLaCroisiere() {
		ScenarioContext.setLastResponse(given().when().get(cruisePath(UspaceMain.DEFAULT_CRUISE_ID)));
	}

	@Alors("la croisière contient le module d'hyperpropulsion {string} avec une puissance de {int}, activé du {string} au {string}")
	public void laCroisiereContientLeModule(String id, int powerLevel, String activationDateTime,
			String deactivationDateTime) {
		Map<String, Object> module = findModuleInCruise(id);

		assertNotNull(module, "Module " + id + " not found in cruise");
		assertEquals(powerLevel, module.get("powerLevel"));
		assertEquals(activationDateTime, module.get("activationDateTime"));
		assertEquals(deactivationDateTime, module.get("deactivationDateTime"));
	}

	@Alors("la croisière contient {int} module(s) d'hyperpropulsion")
	public void laCroisiereContientModules(int expectedCount) {
		assertEquals(expectedCount, getCruiseModules().size());
	}

	@Et("la croisière ne contient pas le module d'hyperpropulsion {string}")
	public void laCroisiereNeContientPasLeModule(String id) {
		assertFalse(getCruiseModules().stream().anyMatch(module -> id.equals(module.get("id"))));
	}

	private Map<String, Object> findModuleInCruise(String id) {
		return getCruiseModules().stream().filter(module -> id.equals(module.get("id"))).findFirst().orElse(null);
	}

	private List<Map<String, Object>> getCruiseModules() {
		Response response = given().when().get(cruisePath(UspaceMain.DEFAULT_CRUISE_ID));
		assertEquals(200, response.statusCode());
		return response.jsonPath().getList("hyperdriveModules");
	}

	private Response addModule(String cruiseId, Map<String, Object> body) {
		return given().contentType(ContentType.JSON).body(body).when()
				.post(cruisePath(cruiseId) + "/hyperdrive-modules");
	}

	private Map<String, Object> validModuleBody() {
		return moduleBody(VALID_ID, VALID_POWER_LEVEL, VALID_ACTIVATION_DAYS, VALID_ACTIVATION_DATE);
	}

	private Map<String, Object> moduleBody(String id, int powerLevel, int activationDays, String activationDate) {
		Map<String, Object> body = new HashMap<>();
		body.put("id", id);
		body.put("powerLevel", powerLevel);
		body.put("activationDays", activationDays);
		body.put("activationDate", activationDate);
		return body;
	}

	private String cruisePath(String cruiseId) {
		return "/cruises/" + cruiseId;
	}
}
