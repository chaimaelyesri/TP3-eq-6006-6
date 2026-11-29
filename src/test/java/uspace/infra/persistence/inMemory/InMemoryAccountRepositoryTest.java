package uspace.infra.persistence.inMemory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uspace.domain.account.Account;
import uspace.domain.account.AccountUsername;
import uspace.domain.account.HomePlanetName;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class InMemoryAccountRepositoryTest {

	private static final HomePlanetName ANY_HOME_PLANET = new HomePlanetName("Mars");

	private InMemoryAccountRepository accountRepository;
	private Account account;
	private Account otherAccount;

	@BeforeEach
	void createRepositoryAndAccounts() {
		accountRepository = new InMemoryAccountRepository();
		account = new Account(new AccountUsername(UUID.randomUUID().toString()), ANY_HOME_PLANET);
		otherAccount = new Account(new AccountUsername(UUID.randomUUID().toString()), ANY_HOME_PLANET);
	}

	@Test
	void givenSavedAccount_whenDelete_thenAccountCannotBeFoundAnymore() {
		accountRepository.save(account);

		accountRepository.delete(account);

		assertNull(accountRepository.findByUsername(account.getUsername()));
	}

	@Test
	void givenTwoSavedAccounts_whenDeleteOne_thenOtherAccountCanStillBeFound() {
		accountRepository.save(account);
		accountRepository.save(otherAccount);

		accountRepository.delete(account);

		assertNotNull(accountRepository.findByUsername(otherAccount.getUsername()));
	}

	@Test
	void givenUnsavedAccount_whenDelete_thenDoNothing() {
		assertDoesNotThrow(() -> accountRepository.delete(account));
	}
}
