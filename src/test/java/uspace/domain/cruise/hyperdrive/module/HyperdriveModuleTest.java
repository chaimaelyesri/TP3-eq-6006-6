package uspace.domain.cruise.hyperdrive.module;

import org.junit.jupiter.api.Test;
import uspace.domain.cruise.dateTime.CruiseDateTime;
import uspace.domain.cruise.hyperdrive.module.id.HyperdriveModuleId;

import java.time.LocalDateTime;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HyperdriveModuleTest {

	private static final LocalDateTime CRUISE_DEPARTURE = LocalDateTime.of(2085, 1, 25, 12, 0);
	private static final LocalDateTime CRUISE_END = LocalDateTime.of(2085, 2, 1, 12, 0);
	private static final CruiseDateTime CRUISE_DEPARTURE_DATE_TIME = new CruiseDateTime(CRUISE_DEPARTURE);
	private static final CruiseDateTime CRUISE_END_DATE_TIME = new CruiseDateTime(CRUISE_END);
	private static final LocalDateTime ANY_ACTIVATION = LocalDateTime.of(2085, 1, 27, 1, 0);
	private static final LocalDateTime ANY_DEACTIVATION = ANY_ACTIVATION.plusDays(2);
	private static final String ANY_ID = "HY-77-V";
	private static final String OTHER_ID = "HY-88-W";
	private static final HyperdriveModule MODULE = createModule(ANY_ID, ANY_ACTIVATION, ANY_DEACTIVATION);

	@Test
	void givenModuleWithSameId_whenHasSameIdThan_thenReturnTrue() {
		HyperdriveModule moduleWithSameId = createModule(ANY_ID, ANY_ACTIVATION.plusDays(3),
				ANY_DEACTIVATION.plusDays(3));

		assertTrue(MODULE.hasSameIdThan(moduleWithSameId));
	}

	@Test
	void givenModuleWithOtherId_whenHasSameIdThan_thenReturnFalse() {
		HyperdriveModule moduleWithOtherId = createModule(OTHER_ID, ANY_ACTIVATION, ANY_DEACTIVATION);

		assertFalse(MODULE.hasSameIdThan(moduleWithOtherId));
	}

	@Test
	void givenActivationAndDeactivationDuringCruise_whenIsActivationBetween_thenReturnTrue() {
		assertTrue(MODULE.isActivationBetween(CRUISE_DEPARTURE_DATE_TIME, CRUISE_END_DATE_TIME));
	}

	@Test
	void givenActivationBeforeCruiseDeparture_whenIsActivationBetween_thenReturnFalse() {
		HyperdriveModule module = createModule(ANY_ID, CRUISE_DEPARTURE.minusHours(1), ANY_DEACTIVATION);

		assertFalse(module.isActivationBetween(CRUISE_DEPARTURE_DATE_TIME, CRUISE_END_DATE_TIME));
	}

	@Test
	void givenDeactivationAfterCruiseEnd_whenIsActivationBetween_thenReturnFalse() {
		HyperdriveModule module = createModule(ANY_ID, ANY_ACTIVATION, CRUISE_END.plusHours(1));

		assertFalse(module.isActivationBetween(CRUISE_DEPARTURE_DATE_TIME, CRUISE_END_DATE_TIME));
	}

	@Test
	void givenModuleActivatedDuringActivationPeriod_whenHasSameActivationPeriodThan_thenReturnTrue() {
		HyperdriveModule other = createModule(OTHER_ID, ANY_ACTIVATION.plusDays(1), ANY_DEACTIVATION.plusDays(1));

		assertTrue(MODULE.hasSameActivationPeriodThan(other));
	}

	@Test
	void givenModuleDeactivatedDuringActivationPeriod_whenHasSameActivationPeriodThan_thenReturnTrue() {
		HyperdriveModule other = createModule(OTHER_ID, ANY_ACTIVATION.minusDays(1), ANY_DEACTIVATION.minusDays(1));

		assertTrue(MODULE.hasSameActivationPeriodThan(other));
	}

	@Test
	void givenModuleWithExactlySameActivationPeriod_whenHasSameActivationPeriodThan_thenReturnTrue() {
		HyperdriveModule other = createModule(OTHER_ID, ANY_ACTIVATION, ANY_DEACTIVATION);

		assertTrue(MODULE.hasSameActivationPeriodThan(other));
	}

	@Test
	void givenModuleCoveringWholeActivationPeriod_whenHasSameActivationPeriodThan_thenReturnTrue() {
		HyperdriveModule other = createModule(OTHER_ID, ANY_ACTIVATION.minusDays(1), ANY_DEACTIVATION.plusDays(1));

		assertTrue(MODULE.hasSameActivationPeriodThan(other));
	}

	@Test
	void givenModuleActivatedWhenModuleIsDeactivated_whenHasSameActivationPeriodThan_thenReturnFalse() {
		HyperdriveModule other = createModule(OTHER_ID, ANY_DEACTIVATION, ANY_DEACTIVATION.plusDays(1));

		assertFalse(MODULE.hasSameActivationPeriodThan(other));
	}

	@Test
	void givenModuleDeactivatedWhenModuleIsActivated_whenHasSameActivationPeriodThan_thenReturnFalse() {
		HyperdriveModule other = createModule(OTHER_ID, ANY_ACTIVATION.minusDays(1), ANY_ACTIVATION);

		assertFalse(MODULE.hasSameActivationPeriodThan(other));
	}

	private static HyperdriveModule createModule(String id, LocalDateTime activation, LocalDateTime deactivation) {
		return new HyperdriveModule(new HyperdriveModuleId(id), new HyperdrivePowerLevel(85),
				new CruiseDateTime(activation), new CruiseDateTime(deactivation), new ArrayList<>());
	}
}
