package uspace.infra.hyperdrive;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import standardHyperdriveStabilitySystem.StandardHyperdriveStabilitySystem;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StandardHyperdriveStabilityValidatorTest {

	private static final String STABLE_MODULE_ID = "HY-77-V";
	private static final String UNSTABLE_MODULE_ID = "HY-222-Z";

	private StandardHyperdriveStabilityValidator validator;

	@BeforeEach
	void createValidatorWithRealExternalSystem() {
		validator = new StandardHyperdriveStabilityValidator(new StandardHyperdriveStabilitySystem());
	}

	@Test
	void givenModuleValidatedByExternalSystem_whenIsHyperdriveModuleStable_thenReturnTrue() {
		assertTrue(validator.isHyperdriveModuleStable(STABLE_MODULE_ID));
	}

	@Test
	void givenModuleRejectedByExternalSystem_whenIsHyperdriveModuleStable_thenReturnFalse() {
		assertFalse(validator.isHyperdriveModuleStable(UNSTABLE_MODULE_ID));
	}
}
