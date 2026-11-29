package uspace.api.cruise.booking.traveler.sportBookingRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uspace.domain.exceptions.MissingParameterException;

import static org.junit.jupiter.api.Assertions.*;

class SportBookingRequestValidatorTest {

	private static final String ANY_SPORT = "Galactic Surfing";

	private SportBookingRequestValidator validator;

	@BeforeEach
	void createValidator() {
		validator = new SportBookingRequestValidator();
	}

	@Test
	void givenRequestWithSport_whenValidate_thenDoNothing() {
		SportBookingRequest request = new SportBookingRequest(ANY_SPORT);

		assertDoesNotThrow(() -> validator.validate(request));
	}

	@Test
	void givenRequestWithoutSport_whenValidate_thenThrowMissingParameterExceptionForSport() {
		SportBookingRequest request = new SportBookingRequest(null);

		MissingParameterException exception = assertThrows(MissingParameterException.class,
				() -> validator.validate(request));

		assertEquals("Missing parameter: sport", exception.getMessage());
	}

	@Test
	void givenNoRequestBody_whenValidate_thenThrowMissingParameterException() {
		assertThrows(MissingParameterException.class, () -> validator.validate(null));
	}
}
