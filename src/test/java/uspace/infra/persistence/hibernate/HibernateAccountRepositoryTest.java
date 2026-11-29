package uspace.infra.persistence.hibernate;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uspace.domain.account.Account;
import uspace.domain.account.AccountUsername;
import uspace.domain.account.HomePlanetName;
import uspace.domain.cruise.booking.BookingId;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HibernateAccountRepositoryTest {

	private static final AccountUsername ANY_USERNAME = new AccountUsername("johndoe");
	private static final AccountUsername OTHER_USERNAME = new AccountUsername("janedoe");
	private static final HomePlanetName ANY_HOME_PLANET = new HomePlanetName("Mars");

	private HibernateAccountRepository accountRepository;

	@BeforeEach
	void createRepository() {
		accountRepository = new HibernateAccountRepository();
	}

	@AfterEach
	void tearDownSession() {
		HibernateUtil.shutdown();
	}

	@Test
	void givenNoSavedAccount_whenFindByUsername_thenReturnNull() {
		assertNull(accountRepository.findByUsername(ANY_USERNAME));
	}

	@Test
	void givenSavedAccount_whenFindByUsername_thenReturnAccountWithSameUsernameAndHomePlanet() {
		accountRepository.save(new Account(ANY_USERNAME, ANY_HOME_PLANET));

		Account foundAccount = accountRepository.findByUsername(ANY_USERNAME);

		assertEquals(ANY_USERNAME, foundAccount.getUsername());
		assertEquals(ANY_HOME_PLANET, foundAccount.getHomePlanetName());
	}

	@Test
	void givenSavedAccountWithoutBooking_whenFindByUsername_thenAccountHasNoBookingId() {
		accountRepository.save(new Account(ANY_USERNAME, ANY_HOME_PLANET));

		Account foundAccount = accountRepository.findByUsername(ANY_USERNAME);

		assertTrue(foundAccount.getBookingIds().isEmpty());
	}

	@Test
	void givenSavedAccountWithBookingIds_whenFindByUsername_thenBookingIdsArePersisted() {
		BookingId bookingId = new BookingId();
		BookingId otherBookingId = new BookingId();
		Account account = new Account(ANY_USERNAME, ANY_HOME_PLANET);
		account.addBookingId(bookingId);
		account.addBookingId(otherBookingId);
		accountRepository.save(account);

		Account foundAccount = accountRepository.findByUsername(ANY_USERNAME);

		assertEquals(List.of(bookingId, otherBookingId), foundAccount.getBookingIds());
	}

	@Test
	void givenSavedAccountModifiedAndSavedAgain_whenFindByUsername_thenModificationIsPersisted() {
		accountRepository.save(new Account(ANY_USERNAME, ANY_HOME_PLANET));
		BookingId newBookingId = new BookingId();
		Account savedAccount = accountRepository.findByUsername(ANY_USERNAME);
		savedAccount.addBookingId(newBookingId);

		accountRepository.save(savedAccount);

		assertEquals(List.of(newBookingId), accountRepository.findByUsername(ANY_USERNAME).getBookingIds());
	}

	@Test
	void givenTwoSavedAccounts_whenFindByUsername_thenReturnRequestedAccount() {
		HomePlanetName otherHomePlanet = new HomePlanetName("Jupiter");
		accountRepository.save(new Account(ANY_USERNAME, ANY_HOME_PLANET));
		accountRepository.save(new Account(OTHER_USERNAME, otherHomePlanet));

		Account foundAccount = accountRepository.findByUsername(OTHER_USERNAME);

		assertEquals(OTHER_USERNAME, foundAccount.getUsername());
		assertEquals(otherHomePlanet, foundAccount.getHomePlanetName());
	}

	@Test
	void givenSavedAccount_whenDelete_thenAccountIsRemovedFromDatabase() {
		Account account = new Account(ANY_USERNAME, ANY_HOME_PLANET);
		accountRepository.save(account);

		accountRepository.delete(account);

		assertNull(accountRepository.findByUsername(ANY_USERNAME));
	}

	@Test
	void givenSavedAccountWithBookingIds_whenDelete_thenAccountIsRemovedFromDatabase() {
		Account account = new Account(ANY_USERNAME, ANY_HOME_PLANET);
		account.addBookingId(new BookingId());
		accountRepository.save(account);

		accountRepository.delete(account);

		assertNull(accountRepository.findByUsername(ANY_USERNAME));
	}

	@Test
	void givenTwoSavedAccounts_whenDeleteOne_thenOtherAccountIsStillInDatabase() {
		Account account = new Account(ANY_USERNAME, ANY_HOME_PLANET);
		accountRepository.save(account);
		accountRepository.save(new Account(OTHER_USERNAME, ANY_HOME_PLANET));

		accountRepository.delete(account);

		assertNotNull(accountRepository.findByUsername(OTHER_USERNAME));
	}

	@Test
	void givenUnsavedAccount_whenDelete_thenDoNothing() {
		Account account = new Account(ANY_USERNAME, ANY_HOME_PLANET);

		assertDoesNotThrow(() -> accountRepository.delete(account));
	}
}
