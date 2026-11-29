package uspace.domain.cruise.hyperdrive;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uspace.domain.cruise.hyperdrive.module.HyperdriveModule;
import uspace.domain.cruise.hyperdrive.module.exceptions.HyperdriveModuleAlreadyExistsException;
import uspace.domain.cruise.hyperdrive.module.exceptions.HyperdriveModuleConflictException;
import uspace.domain.cruise.hyperdrive.module.exceptions.InvalidHyperdriveModuleIdException;
import uspace.domain.cruise.hyperdrive.module.id.HyperdriveModuleId;
import uspace.domain.cruise.hyperdrive.module.id.HyperdriveModuleIdValidator;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HyperdriveInventoryTest {

	private static final HyperdriveModuleId ANY_ID = new HyperdriveModuleId("HY-77-V");

	private HyperdriveInventory inventory;
	@Mock
	private HyperdriveModuleIdValidator idValidatorMock;
	@Mock
	private HyperdriveModule existingModuleMock;
	@Mock
	private HyperdriveModule newModuleMock;

	@BeforeEach
	void createInventoryWithExistingModule() {
		List<HyperdriveModule> modules = new ArrayList<>(List.of(existingModuleMock));
		inventory = new HyperdriveInventory(new HyperdriveInventoryId(), modules, idValidatorMock);
	}

	@Test
	void givenModuleWithInvalidId_whenAddHyperdriveModule_thenThrowInvalidHyperdriveModuleIdException() {
		when(newModuleMock.getId()).thenReturn(ANY_ID);
		when(idValidatorMock.isValid(ANY_ID)).thenReturn(false);

		assertThrows(InvalidHyperdriveModuleIdException.class, () -> inventory.addHyperdriveModule(newModuleMock));
	}

	@Test
	void givenModuleWithIdAlreadyInInventory_whenAddHyperdriveModule_thenThrowHyperdriveModuleAlreadyExistsException() {
		givenValidId();
		when(existingModuleMock.hasSameIdThan(newModuleMock)).thenReturn(true);

		assertThrows(HyperdriveModuleAlreadyExistsException.class,
				() -> inventory.addHyperdriveModule(newModuleMock));
	}

	@Test
	void givenModuleActiveDuringAnotherModuleActivation_whenAddHyperdriveModule_thenThrowHyperdriveModuleConflictException() {
		givenValidId();
		when(existingModuleMock.hasSameIdThan(newModuleMock)).thenReturn(false);
		when(existingModuleMock.hasSameActivationPeriodThan(newModuleMock)).thenReturn(true);

		assertThrows(HyperdriveModuleConflictException.class, () -> inventory.addHyperdriveModule(newModuleMock));
	}

	@Test
	void givenModuleRejected_whenAddHyperdriveModule_thenModuleIsNotAdded() {
		givenValidId();
		when(existingModuleMock.hasSameIdThan(newModuleMock)).thenReturn(true);

		assertThrows(HyperdriveModuleAlreadyExistsException.class,
				() -> inventory.addHyperdriveModule(newModuleMock));

		assertFalse(inventory.getAllHyperdriveModules().contains(newModuleMock));
	}

	@Test
	void givenValidModuleWithoutConflict_whenAddHyperdriveModule_thenModuleIsAddedToInventory() {
		givenValidId();
		when(existingModuleMock.hasSameIdThan(newModuleMock)).thenReturn(false);
		when(existingModuleMock.hasSameActivationPeriodThan(newModuleMock)).thenReturn(false);

		inventory.addHyperdriveModule(newModuleMock);

		assertTrue(inventory.getAllHyperdriveModules().contains(newModuleMock));
	}

	private void givenValidId() {
		when(newModuleMock.getId()).thenReturn(ANY_ID);
		when(idValidatorMock.isValid(any())).thenReturn(true);
	}
}
