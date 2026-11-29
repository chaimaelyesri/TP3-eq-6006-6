package uspace.application.account;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uspace.domain.account.Account;
import uspace.domain.account.AccountRepository;
import uspace.domain.account.AccountUsername;
import uspace.domain.account.exceptions.AccountCannotBeDeletedException;
import uspace.domain.account.exceptions.AccountNotFoundException;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

	private static final String ANY_USERNAME_STR = "johndoe";
	private static final AccountUsername ANY_USERNAME = new AccountUsername(ANY_USERNAME_STR);

	private AccountService accountService;
	@Mock
	private AccountRepository accountRepositoryMock;
	@Mock
	private AccountAssembler accountAssemblerMock;
	@Mock
	private Account accountMock;

	@BeforeEach
	void createAccountService() {
		accountService = new AccountService(accountRepositoryMock, accountAssemblerMock);
	}

	@Test
	void givenNonExistingAccount_whenDeleteAccount_thenThrowAccountNotFoundException() {
		givenNonExistingAccount();

		Executable deleteAccount = () -> accountService.deleteAccount(ANY_USERNAME_STR);

		assertThrows(AccountNotFoundException.class, deleteAccount);
	}

	@Test
	void givenNonExistingAccount_whenDeleteAccount_thenDoNotDeleteAnything() {
		givenNonExistingAccount();

		assertThrows(AccountNotFoundException.class, () -> accountService.deleteAccount(ANY_USERNAME_STR));

		verify(accountRepositoryMock, never()).delete(any());
	}

	@Test
	void givenExistingAccount_whenDeleteAccount_thenValidateAccountCanBeDeletedBeforeDeletingIt() {
		givenExistingAccount();

		accountService.deleteAccount(ANY_USERNAME_STR);

		InOrder inOrder = inOrder(accountMock, accountRepositoryMock);
		inOrder.verify(accountMock).validateCanBeDeleted();
		inOrder.verify(accountRepositoryMock).delete(accountMock);
	}

	@Test
	void givenAccountThatCannotBeDeleted_whenDeleteAccount_thenThrowAccountCannotBeDeletedException() {
		givenExistingAccountThatCannotBeDeleted();

		Executable deleteAccount = () -> accountService.deleteAccount(ANY_USERNAME_STR);

		assertThrows(AccountCannotBeDeletedException.class, deleteAccount);
	}

	@Test
	void givenAccountThatCannotBeDeleted_whenDeleteAccount_thenDoNotDeleteAccount() {
		givenExistingAccountThatCannotBeDeleted();

		assertThrows(AccountCannotBeDeletedException.class, () -> accountService.deleteAccount(ANY_USERNAME_STR));

		verify(accountRepositoryMock, never()).delete(any());
	}

	private void givenNonExistingAccount() {
		when(accountRepositoryMock.findByUsername(ANY_USERNAME)).thenReturn(null);
	}

	private void givenExistingAccount() {
		when(accountRepositoryMock.findByUsername(ANY_USERNAME)).thenReturn(accountMock);
	}

	private void givenExistingAccountThatCannotBeDeleted() {
		givenExistingAccount();
		doThrow(AccountCannotBeDeletedException.class).when(accountMock).validateCanBeDeleted();
	}
}
