package uspace.domain.cruise.hyperdrive.module.id;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HyperdriveModuleIdValidatorHYStandardTest {

	private HyperdriveModuleIdValidatorHYStandard validator;

	@BeforeEach
	void createValidator() {
		validator = new HyperdriveModuleIdValidatorHYStandard();
	}

	@ParameterizedTest
	@ValueSource(strings = {"HY-1-A", "HY-77-V", "HY-999-Z"})
	void givenIdWithHYPrefixOneToThreeDigitsAndOneUppercaseLetter_whenIsValid_thenReturnTrue(String id) {
		boolean isValid = validator.isValid(new HyperdriveModuleId(id));

		assertTrue(isValid);
	}

	@ParameterizedTest
	@ValueSource(strings = {"HY--A", "HY-1234-A", "HY-77-v", "HY-77-VV", "HY-77-", "XY-77-V", "hy-77-V", "HY77V",
			"HY-7A-V", " HY-77-V", ""})
	void givenIdNotRespectingFormat_whenIsValid_thenReturnFalse(String id) {
		boolean isValid = validator.isValid(new HyperdriveModuleId(id));

		assertFalse(isValid);
	}

	@Test
	void givenNullId_whenIsValid_thenReturnFalse() {
		boolean isValid = validator.isValid(null);

		assertFalse(isValid);
	}
}
