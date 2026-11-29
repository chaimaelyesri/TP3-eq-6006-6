package uspace.cucumber;

import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.restassured.RestAssured;
import uspace.UspaceMain;
import uspace.api.ConfigurationServerRest;

public class ServerHooks {

	@BeforeAll
	public static void startServer() {
		ConfigurationServerRest.useInMemoryRepositories();
		UspaceMain.runForTest();
		RestAssured.port = UspaceMain.PORT;
	}

	@AfterAll
	public static void stopServer() throws Exception {
		UspaceMain.stop();
	}

	@Before
	public void resetScenarioContext() {
		ScenarioContext.reset();
	}

	@Before
	public void resetDefaultCruise() {
		UspaceMain.resetDefaultCruise();
	}
}
