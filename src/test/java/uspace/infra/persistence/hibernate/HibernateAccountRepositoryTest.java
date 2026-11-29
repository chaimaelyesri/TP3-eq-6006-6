package uspace.infra.persistence.hibernate;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uspace.domain.account.Account;
import uspace.domain.account.AccountUsername;
import uspace.domain.account.HomePlanetName;
import uspace.domain.cruise.booking.BookingId;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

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
