package uspace.domain.account;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import uspace.domain.account.exceptions.AccountCannotBeDeletedException;
import uspace.domain.cruise.booking.BookingId;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountTest {

	private static final AccountUsername ANY_USERNAME = new AccountUsername("johndoe");
	private static final HomePlanetName ANY_NON_EARTH_PLANET = new HomePlanetName("Mars");
	private static final HomePlanetName EARTH = new HomePlanetName("eArTh");

	@Test
	void givenAccountWithoutBookingAndNotFromEarth_whenValidateCanBeDeleted_thenDoNotThrow() {
		Account account = new Account(ANY_USERNAME, ANY_NON_EARTH_PLANET);

		assertDoesNotThrow(account::validateCanBeDeleted);
	}

	@Test
	void givenAccountWithBooking_whenValidateCanBeDeleted_thenThrowAccountCannotBeDeletedException() {
		Account account = new Account(ANY_USERNAME, ANY_NON_EARTH_PLANET);
		account.addBookingId(new BookingId());

		Executable validateCanBeDeleted = account::validateCanBeDeleted;

		assertThrows(AccountCannotBeDeletedException.class, validateCanBeDeleted);
	}

	@Test
	void givenAccountFromEarth_whenValidateCanBeDeleted_thenThrowAccountCannotBeDeletedException() {
		Account account = new Account(ANY_USERNAME, EARTH);

		Executable validateCanBeDeleted = account::validateCanBeDeleted;

		assertThrows(AccountCannotBeDeletedException.class, validateCanBeDeleted);
	}
}
