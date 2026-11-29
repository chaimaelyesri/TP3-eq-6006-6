package uspace.api.cruise.hyperdrive;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import uspace.application.cruise.hyperdrive.dtos.NewHyperdriveModuleDto;
import uspace.domain.exceptions.InvalidParameterException;
import uspace.domain.exceptions.MissingParameterException;

import static org.junit.jupiter.api.Assertions.*;

class NewHyperdriveModuleValidatorTest {

	private static final String ANY_ID = "HY-77-V";
	private static final int ANY_POWER_LEVEL = 85;
	private static final int ANY_ACTIVATION_DAYS = 2;
	private static final String ANY_ACTIVATION_DATE = "2085-01-26";
	private static final int ABSENT_INT = 0;
	private static final int NEGATIVE_INT = -1;

	private NewHyperdriveModuleValidator validator;

	@BeforeEach
	void createValidator() {
		validator = new NewHyperdriveModuleValidator();
	}

	@Test
	void givenAllParametersValid_whenValidate_thenDoNothing() {
		NewHyperdriveModuleDto dto = new NewHyperdriveModuleDto(ANY_ID, ANY_POWER_LEVEL, ANY_ACTIVATION_DAYS,
				ANY_ACTIVATION_DATE);

		assertDoesNotThrow(() -> validator.validate(dto));
	}

	@Test
	void givenMissingId_whenValidate_thenThrowMissingParameterExceptionForId() {
		NewHyperdriveModuleDto dto = new NewHyperdriveModuleDto(null, ANY_POWER_LEVEL, ANY_ACTIVATION_DAYS,
				ANY_ACTIVATION_DATE);

		assertMissingParameter("id", () -> validator.validate(dto));
	}

	@Test
	void givenPowerLevelEqualToZero_whenValidate_thenThrowMissingParameterExceptionForPowerLevel() {
		NewHyperdriveModuleDto dto = new NewHyperdriveModuleDto(ANY_ID, ABSENT_INT, ANY_ACTIVATION_DAYS,
				ANY_ACTIVATION_DATE);

		assertMissingParameter("powerLevel", () -> validator.validate(dto));
	}

	@Test
	void givenNegativePowerLevel_whenValidate_thenThrowInvalidParameterException() {
		NewHyperdriveModuleDto dto = new NewHyperdriveModuleDto(ANY_ID, NEGATIVE_INT, ANY_ACTIVATION_DAYS,
				ANY_ACTIVATION_DATE);

		InvalidParameterException exception = assertThrows(InvalidParameterException.class,
				() -> validator.validate(dto));

		assertEquals("Power level must be a positive number", exception.getMessage());
	}

	@Test
	void givenActivationDaysEqualToZero_whenValidate_thenThrowMissingParameterExceptionForActivationDays() {
		NewHyperdriveModuleDto dto = new NewHyperdriveModuleDto(ANY_ID, ANY_POWER_LEVEL, ABSENT_INT,
				ANY_ACTIVATION_DATE);

		assertMissingParameter("activationDays", () -> validator.validate(dto));
	}

	@Test
	void givenNegativeActivationDays_whenValidate_thenThrowInvalidParameterException() {
		NewHyperdriveModuleDto dto = new NewHyperdriveModuleDto(ANY_ID, ANY_POWER_LEVEL, NEGATIVE_INT,
				ANY_ACTIVATION_DATE);

		InvalidParameterException exception = assertThrows(InvalidParameterException.class,
				() -> validator.validate(dto));

		assertEquals("Activation days must be a positive number", exception.getMessage());
	}

	@Test
	void givenMissingActivationDate_whenValidate_thenThrowMissingParameterExceptionForActivationDate() {
		NewHyperdriveModuleDto dto = new NewHyperdriveModuleDto(ANY_ID, ANY_POWER_LEVEL, ANY_ACTIVATION_DAYS, null);

		assertMissingParameter("activationDate", () -> validator.validate(dto));
	}

	private void assertMissingParameter(String parameterName, Executable validate) {
		MissingParameterException exception = assertThrows(MissingParameterException.class, validate);
		assertEquals("Missing parameter: " + parameterName, exception.getMessage());
	}
}
