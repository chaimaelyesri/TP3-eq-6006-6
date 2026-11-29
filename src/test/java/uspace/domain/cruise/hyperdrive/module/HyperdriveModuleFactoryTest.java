package uspace.domain.cruise.hyperdrive.module;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uspace.domain.cruise.dateTime.CruiseDateTime;
import uspace.domain.cruise.hyperdrive.module.id.HyperdriveModuleId;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HyperdriveModuleFactoryTest {

	private static final LocalTime ACTIVATION_TIME = LocalTime.of(1, 0);
	private static final String ANY_ID = "HY-77-V";
	private static final int ANY_POWER_LEVEL = 85;
	private static final int ANY_ACTIVATION_DAYS = 2;
	private static final LocalDate ANY_ACTIVATION_DATE = LocalDate.of(2085, 1, 26);

	private HyperdriveModule module;

	@BeforeEach
	void createModule() {
		HyperdriveModuleFactory factory = new HyperdriveModuleFactory(ACTIVATION_TIME);
		module = factory.create(ANY_ID, ANY_POWER_LEVEL, ANY_ACTIVATION_DAYS, ANY_ACTIVATION_DATE);
	}

	@Test
	void whenCreate_thenModuleHasGivenIdAndPowerLevel() {
		assertEquals(new HyperdriveModuleId(ANY_ID), module.getId());
		assertEquals(new HyperdrivePowerLevel(ANY_POWER_LEVEL), module.getPowerLevel());
	}

	@Test
	void whenCreate_thenModuleIsActivatedOnActivationDateAtActivationTime() {
		CruiseDateTime expected = new CruiseDateTime(LocalDateTime.of(ANY_ACTIVATION_DATE, ACTIVATION_TIME));

		assertEquals(expected, module.getActivationDateTime());
	}

	@Test
	void whenCreate_thenModuleIsDeactivatedAfterActivationDays() {
		CruiseDateTime expected = new CruiseDateTime(
				LocalDateTime.of(ANY_ACTIVATION_DATE, ACTIVATION_TIME).plusDays(ANY_ACTIVATION_DAYS));

		assertEquals(expected, module.getDeactivationDateTime());
	}

	@Test
	void whenCreate_thenModuleHasNoMaintenance() {
		assertTrue(module.getMaintenances().isEmpty());
	}
}
