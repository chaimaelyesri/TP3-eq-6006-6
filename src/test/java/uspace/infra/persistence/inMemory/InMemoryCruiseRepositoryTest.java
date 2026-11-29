package uspace.infra.persistence.inMemory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uspace.domain.cruise.Cruise;
import uspace.domain.cruise.CruiseId;
import uspace.domain.cruise.dateTime.CruiseDateTime;
import uspace.domain.cruise.hyperdrive.HyperdriveInventory;
import uspace.domain.cruise.hyperdrive.HyperdriveInventoryId;
import uspace.domain.cruise.hyperdrive.module.HyperdriveModule;
import uspace.domain.cruise.hyperdrive.module.HyperdriveModuleFactory;
import uspace.domain.cruise.hyperdrive.module.id.HyperdriveModuleId;
import uspace.domain.cruise.hyperdrive.module.id.HyperdriveModuleIdValidatorHYStandard;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryCruiseRepositoryTest {

	private static final CruiseDateTime DEPARTURE = new CruiseDateTime(LocalDateTime.of(2085, 1, 25, 12, 0));
	private static final CruiseDateTime END = new CruiseDateTime(LocalDateTime.of(2085, 2, 1, 12, 0));
	private static final HyperdriveModuleFactory MODULE_FACTORY = new HyperdriveModuleFactory(LocalTime.of(1, 0));
	private static final String ANY_MODULE_ID = "HY-77-V";
	private static final String OTHER_MODULE_ID = "HY-88-W";

	private InMemoryCruiseRepository cruiseRepository;
	private CruiseId cruiseId;

	@BeforeEach
	void saveCruiseWithoutHyperdriveModule() {
		cruiseRepository = new InMemoryCruiseRepository();
		cruiseId = new CruiseId(UUID.randomUUID().toString());
		HyperdriveInventory inventory = new HyperdriveInventory(new HyperdriveInventoryId(), new ArrayList<>(),
				new HyperdriveModuleIdValidatorHYStandard());
		cruiseRepository.save(new Cruise(cruiseId, DEPARTURE, END, null, null, null, inventory, null, null));
	}

	@Test
	void givenModuleAddedToSavedCruise_whenFindById_thenModuleCanBeRetrievedByItsId() {
		addModuleAndSave(ANY_MODULE_ID, LocalDate.of(2085, 1, 26));

		Cruise foundCruise = cruiseRepository.findById(cruiseId);

		HyperdriveModule foundModule = findModule(foundCruise.getHyperdriveModules(), ANY_MODULE_ID);
		assertEquals(new HyperdriveModuleId(ANY_MODULE_ID), foundModule.getId());
	}

	@Test
	void givenTwoModulesAddedToSavedCruise_whenFindById_thenBothModulesAreRetrieved() {
		addModuleAndSave(ANY_MODULE_ID, LocalDate.of(2085, 1, 26));
		addModuleAndSave(OTHER_MODULE_ID, LocalDate.of(2085, 1, 29));

		Cruise foundCruise = cruiseRepository.findById(cruiseId);

		List<HyperdriveModule> modules = foundCruise.getHyperdriveModules();
		assertEquals(2, modules.size());
		assertTrue(modules.stream().anyMatch(module -> module.getId().equals(new HyperdriveModuleId(OTHER_MODULE_ID))));
	}

	private void addModuleAndSave(String moduleId, LocalDate activationDate) {
		Cruise cruise = cruiseRepository.findById(cruiseId);
		cruise.addHyperdriveModule(MODULE_FACTORY.create(moduleId, 85, 2, activationDate));
		cruiseRepository.save(cruise);
	}

	private HyperdriveModule findModule(List<HyperdriveModule> modules, String moduleId) {
		return modules.stream().filter(module -> module.getId().equals(new HyperdriveModuleId(moduleId))).findFirst()
				.orElseThrow();
	}
}
