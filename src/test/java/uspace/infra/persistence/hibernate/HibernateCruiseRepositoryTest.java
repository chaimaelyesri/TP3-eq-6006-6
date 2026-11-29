package uspace.infra.persistence.hibernate;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uspace.domain.cruise.Cruise;
import uspace.domain.cruise.CruiseId;
import uspace.domain.cruise.booking.Booking;
import uspace.domain.cruise.booking.BookingId;
import uspace.domain.cruise.booking.CruiseBookings;
import uspace.domain.cruise.booking.CruiseBookingsId;
import uspace.domain.cruise.booking.traveler.AdultTraveler;
import uspace.domain.cruise.booking.traveler.SeniorTraveler;
import uspace.domain.cruise.booking.traveler.Traveler;
import uspace.domain.cruise.booking.traveler.TravelerCategory;
import uspace.domain.cruise.booking.traveler.TravelerId;
import uspace.domain.cruise.booking.traveler.TravelerName;
import uspace.domain.cruise.booking.traveler.badge.Badge;
import uspace.domain.cruise.cabin.CabinAvailabilities;
import uspace.domain.cruise.cabin.CabinAvailabilitiesId;
import uspace.domain.cruise.cabin.CabinType;
import uspace.domain.cruise.cabin.exceptions.CabinTypeNotAvailableException;
import uspace.domain.cruise.crew.Crew;
import uspace.domain.cruise.crew.CrewId;
import uspace.domain.cruise.crew.CrewMemberCollection;
import uspace.domain.cruise.crew.crewMember.CrewMember;
import uspace.domain.cruise.crew.crewMember.CrewMemberName;
import uspace.domain.cruise.crew.crewMember.employeeId.EmployeeId;
import uspace.domain.cruise.crew.crewMember.employeeId.EmployeeIdValidatorRegex;
import uspace.domain.cruise.dateTime.CruiseDateTime;
import uspace.domain.cruise.hyperdrive.HyperdriveInventory;
import uspace.domain.cruise.hyperdrive.HyperdriveInventoryId;
import uspace.domain.cruise.hyperdrive.module.HyperdriveModule;
import uspace.domain.cruise.hyperdrive.module.HyperdriveModuleFactory;
import uspace.domain.cruise.hyperdrive.module.HyperdrivePowerLevel;
import uspace.domain.cruise.hyperdrive.module.id.HyperdriveModuleId;
import uspace.domain.cruise.hyperdrive.module.id.HyperdriveModuleIdValidatorHYStandard;
import uspace.domain.cruise.hyperdrive.module.maintenance.HyperdriveMaintenance;
import uspace.domain.cruise.hyperdrive.module.maintenance.HyperdriveMaintenanceDuration;
import uspace.domain.cruise.hyperdrive.module.maintenance.HyperdriveMaintenanceId;
import uspace.domain.cruise.oxygen.Oxygen;
import uspace.domain.cruise.oxygen.OxygenCalculatorFactory;
import uspace.domain.cruise.sport.Sport;
import uspace.domain.cruise.sport.SportAudience;
import uspace.domain.cruise.sport.SportName;
import uspace.domain.cruise.sport.exceptions.SportAlreadyBookedException;
import uspace.domain.cruise.zeroGravityExperience.ZeroGravityExperience;
import uspace.domain.cruise.zeroGravityExperience.ZeroGravityExperienceId;
import uspace.domain.cruise.zeroGravityExperience.exceptions.ZeroGravityExperienceAlreadyBookedException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

class HibernateCruiseRepositoryTest {

	private static final CruiseId CRUISE_ID = new CruiseId("H2_TEST_CRUISE");
	private static final CruiseId OTHER_CRUISE_ID = new CruiseId("OTHER_H2_TEST_CRUISE");
	private static final CruiseDateTime DEPARTURE = new CruiseDateTime(LocalDateTime.of(2085, 1, 25, 12, 0));
	private static final CruiseDateTime END = new CruiseDateTime(LocalDateTime.of(2085, 2, 1, 12, 0));
	private static final CruiseDateTime BOOKING_DATE_TIME = new CruiseDateTime(LocalDateTime.of(2084, 4, 8, 12, 30));
	private static final CruiseDateTime DATE_TIME_DURING_CRUISE = new CruiseDateTime(
			LocalDateTime.of(2085, 1, 28, 12, 0));
	private static final int STANDARD_CABINS = 2;
	private static final int SUITE_CABINS = 5;
	private static final Oxygen ANY_OXYGEN_CONSUMPTION = new Oxygen(10);
	private static final BookingId SENIOR_BOOKING_ID = new BookingId();
	private static final TravelerId SENIOR_ID = new TravelerId();
	private static final TravelerName SENIOR_NAME = new TravelerName("Bob");
	private static final EmployeeId EMPLOYEE_ID = new EmployeeId("ABC123");
	private static final String MODULE_ID = "HY-77-V";
	private static final int MODULE_POWER_LEVEL = 3;
	private static final Sport SENIOR_SPORT = new Sport(new SportName("Moonlight Yoga"), SportAudience.SENIOR);
	private static final Sport SPORT_FOR_ALL = new Sport(new SportName("Galactic Surfing"), SportAudience.ALL);

	private HibernateCruiseRepository cruiseRepository;

	@BeforeEach
	void saveCruiseWithOneSeniorBooking() {
		cruiseRepository = new HibernateCruiseRepository();
		cruiseRepository.save(createCruise(CRUISE_ID, SENIOR_BOOKING_ID, SENIOR_ID));
	}

	@AfterEach
	void tearDownSession() {
		HibernateUtil.shutdown();
	}

	@Test
	void givenNoCruiseSavedWithId_whenFindById_thenReturnNull() {
		assertNull(cruiseRepository.findById(new CruiseId("UNKNOWN_CRUISE")));
	}

	@Test
	void givenSavedCruise_whenFindById_thenReturnCruiseWithSameIdAndDates() {
		Cruise foundCruise = cruiseRepository.findById(CRUISE_ID);

		assertEquals(CRUISE_ID, foundCruise.getId());
		assertEquals(DEPARTURE, foundCruise.getDepartureDateTime());
		assertEquals(END, foundCruise.getEndDateTime());
	}

	@Test
	void givenTwoSavedCruises_whenFindById_thenReturnRequestedCruise() {
		cruiseRepository.save(createCruise(OTHER_CRUISE_ID, new BookingId(), new TravelerId()));

		assertEquals(OTHER_CRUISE_ID, cruiseRepository.findById(OTHER_CRUISE_ID).getId());
		assertEquals(CRUISE_ID, cruiseRepository.findById(CRUISE_ID).getId());
	}

	@Test
	void givenSavedCruise_whenFindById_thenBookingAndTravelersArePersisted() {
		Booking booking = cruiseRepository.findById(CRUISE_ID).findBookingById(SENIOR_BOOKING_ID);

		assertEquals(CabinType.SUITE, booking.getCabinType());
		assertEquals(BOOKING_DATE_TIME, booking.getBookingDateTime());
		Traveler traveler = booking.getTravelers().get(0);
		assertEquals(SENIOR_ID, traveler.getId());
		assertEquals(SENIOR_NAME, traveler.getName());
		assertEquals(TravelerCategory.SENIOR, traveler.getCategory());
	}

	@Test
	void givenBookingAddedToSavedCruise_whenFindById_thenNewBookingIsPersisted() {
		BookingId newBookingId = new BookingId();
		updateCruise(cruise -> cruise.processBooking(createAdultBooking(newBookingId, CabinType.SUITE)));

		Booking foundBooking = cruiseRepository.findById(CRUISE_ID).findBookingById(newBookingId);

		assertNotNull(foundBooking);
		assertEquals(TravelerCategory.ADULT, foundBooking.getTravelers().get(0).getCategory());
	}

	@Test
	void givenAllStandardCabinsBookedAndSaved_whenBookStandardCabinAfterReload_thenThrowCabinTypeNotAvailableException() {
		for (int i = 0; i < STANDARD_CABINS; i++) {
			updateCruise(cruise -> cruise.processBooking(createAdultBooking(new BookingId(), CabinType.STANDARD)));
		}
		Cruise reloadedCruise = cruiseRepository.findById(CRUISE_ID);

		assertThrows(CabinTypeNotAvailableException.class,
				() -> reloadedCruise.processBooking(createAdultBooking(new BookingId(), CabinType.STANDARD)));
	}

	@Test
	void givenCrewMemberAddedAndSaved_whenFindById_thenCrewMemberIsPersisted() {
		updateCruise(cruise -> cruise.addCrewMember(createCrewMember()));

		List<CrewMember> crewMembers = cruiseRepository.findById(CRUISE_ID).getCrewMembers();

		assertEquals(1, crewMembers.size());
		assertEquals(EMPLOYEE_ID, crewMembers.get(0).getEmployeeId());
		assertEquals(ANY_OXYGEN_CONSUMPTION, crewMembers.get(0).getOxygenConsumptionPerMinute());
	}

	@Test
	void givenHyperdriveModuleAddedAndSaved_whenFindById_thenModuleIsPersisted() {
		updateCruise(cruise -> cruise.addHyperdriveModule(createHyperdriveModule()));

		List<HyperdriveModule> modules = cruiseRepository.findById(CRUISE_ID).getHyperdriveModules();

		assertEquals(1, modules.size());
		HyperdriveModule module = modules.get(0);
		assertEquals(new HyperdriveModuleId(MODULE_ID), module.getId());
		assertEquals(new HyperdrivePowerLevel(MODULE_POWER_LEVEL), module.getPowerLevel());
		assertEquals(new CruiseDateTime(LocalDateTime.of(2085, 1, 26, 1, 0)), module.getActivationDateTime());
		assertEquals(new CruiseDateTime(LocalDateTime.of(2085, 1, 28, 1, 0)), module.getDeactivationDateTime());
	}

	@Test
	void givenMaintenanceAddedToSavedModule_whenFindById_thenMaintenanceIsPersisted() {
		updateCruise(cruise -> {
			cruise.addCrewMember(createCrewMember());
			cruise.addHyperdriveModule(createHyperdriveModule());
		});
		HyperdriveMaintenanceDuration duration = new HyperdriveMaintenanceDuration(MODULE_POWER_LEVEL);
		updateCruise(cruise -> cruise.addHyperdriveMaintenance(new HyperdriveModuleId(MODULE_ID),
				new HyperdriveMaintenance(new HyperdriveMaintenanceId(), duration, new ArrayList<>(List.of(EMPLOYEE_ID)))));

		List<HyperdriveMaintenance> maintenances = cruiseRepository.findById(CRUISE_ID).getHyperdriveModules().get(0)
				.getMaintenances();

		assertEquals(1, maintenances.size());
		assertEquals(duration, maintenances.get(0).getDuration());
		assertEquals(List.of(EMPLOYEE_ID), maintenances.get(0).getEmployeeIds());
	}

	@Test
	void givenZeroGravityExperienceBookedAndSaved_whenBookAgainAfterReload_thenThrowZeroGravityExperienceAlreadyBookedException() {
		updateCruise(cruise -> cruise.bookZeroGravityExperience(SENIOR_BOOKING_ID, SENIOR_ID, BOOKING_DATE_TIME));
		Cruise reloadedCruise = cruiseRepository.findById(CRUISE_ID);

		assertThrows(ZeroGravityExperienceAlreadyBookedException.class,
				() -> reloadedCruise.bookZeroGravityExperience(SENIOR_BOOKING_ID, SENIOR_ID, BOOKING_DATE_TIME));
	}

	@Test
	void givenZeroGravityExperienceBookedAndSaved_whenFindById_thenTravelerBadgesArePersisted() {
		updateCruise(cruise -> cruise.bookZeroGravityExperience(SENIOR_BOOKING_ID, SENIOR_ID, BOOKING_DATE_TIME));

		assertEquals(List.of(Badge.ZERO_G, Badge.STILL_GOT_IT), findSenior().getBadges());
	}

	@Test
	void givenSavedCruise_whenCalculateRequiredOxygenAfterReload_thenSameResultAsBeforeSaving() {
		Cruise cruiseBeforeSaving = createCruise(OTHER_CRUISE_ID, new BookingId(), new TravelerId());
		Oxygen expectedOxygen = cruiseBeforeSaving.calculateRequiredOxygen(DATE_TIME_DURING_CRUISE);
		cruiseRepository.save(cruiseBeforeSaving);

		Oxygen requiredOxygen = cruiseRepository.findById(OTHER_CRUISE_ID).calculateRequiredOxygen(DATE_TIME_DURING_CRUISE);

		assertEquals(expectedOxygen, requiredOxygen);
	}

	@Test
	void givenTravelerWhoBookedSport_whenFindById_thenBookedSportAndBadgeArePersisted() {
		updateCruise(cruise -> cruise.bookSport(SENIOR_BOOKING_ID, SENIOR_ID, SENIOR_SPORT));

		Traveler senior = findSenior();

		assertTrue(senior.hasBookedSport(SENIOR_SPORT.getName()));
		assertEquals(List.of(Badge.SPORTY), senior.getBadges());
	}

	@Test
	void givenTravelerWhoBookedTwoSports_whenFindById_thenBothSportsAndBadgesArePersisted() {
		updateCruise(cruise -> cruise.bookSport(SENIOR_BOOKING_ID, SENIOR_ID, SENIOR_SPORT));
		updateCruise(cruise -> cruise.bookSport(SENIOR_BOOKING_ID, SENIOR_ID, SPORT_FOR_ALL));

		Traveler senior = findSenior();

		assertTrue(senior.hasBookedSport(SENIOR_SPORT.getName()));
		assertTrue(senior.hasBookedSport(SPORT_FOR_ALL.getName()));
		assertEquals(List.of(Badge.SPORTY, Badge.SUPER_SPORTY), senior.getBadges());
	}

	@Test
	void givenTravelerWhoBookedSport_whenBookSameSportAfterReload_thenThrowSportAlreadyBookedException() {
		updateCruise(cruise -> cruise.bookSport(SENIOR_BOOKING_ID, SENIOR_ID, SENIOR_SPORT));
		Cruise reloadedCruise = cruiseRepository.findById(CRUISE_ID);

		assertThrows(SportAlreadyBookedException.class,
				() -> reloadedCruise.bookSport(SENIOR_BOOKING_ID, SENIOR_ID, SENIOR_SPORT));
	}

	private void updateCruise(Consumer<Cruise> update) {
		Cruise cruise = cruiseRepository.findById(CRUISE_ID);
		update.accept(cruise);
		cruiseRepository.save(cruise);
	}

	private Traveler findSenior() {
		return cruiseRepository.findById(CRUISE_ID).findBookingById(SENIOR_BOOKING_ID).getTravelers().get(0);
	}

	private static Booking createAdultBooking(BookingId bookingId, CabinType cabinType) {
		Traveler adult = new AdultTraveler(new TravelerId(), new TravelerName("Alice"), new ArrayList<>(),
				ANY_OXYGEN_CONSUMPTION);
		return new Booking(bookingId, new ArrayList<>(List.of(adult)), cabinType, BOOKING_DATE_TIME);
	}

	private static CrewMember createCrewMember() {
		return new CrewMember(EMPLOYEE_ID, new CrewMemberName("Jane"), ANY_OXYGEN_CONSUMPTION);
	}

	private static HyperdriveModule createHyperdriveModule() {
		return new HyperdriveModuleFactory(LocalTime.of(1, 0)).create(MODULE_ID, MODULE_POWER_LEVEL, 2,
				LocalDate.of(2085, 1, 26));
	}

	private static Cruise createCruise(CruiseId cruiseId, BookingId bookingId, TravelerId seniorId) {
		Traveler senior = new SeniorTraveler(seniorId, SENIOR_NAME, new ArrayList<>(), ANY_OXYGEN_CONSUMPTION);
		Booking seniorBooking = new Booking(bookingId, new ArrayList<>(List.of(senior)), CabinType.SUITE,
				BOOKING_DATE_TIME);

		return new Cruise(cruiseId, DEPARTURE, END,
				new CabinAvailabilities(new CabinAvailabilitiesId(),
						new HashMap<>(Map.of(CabinType.STANDARD, STANDARD_CABINS, CabinType.SUITE, SUITE_CABINS))),
				new CruiseBookings(new CruiseBookingsId(), new HashMap<>(Map.of(bookingId, seniorBooking))),
				new ZeroGravityExperience(new ZeroGravityExperienceId(), 10),
				new HyperdriveInventory(new HyperdriveInventoryId(), new ArrayList<>(),
						new HyperdriveModuleIdValidatorHYStandard()),
				new Crew(new CrewId(), new CrewMemberCollection(new HashMap<>()),
						EmployeeIdValidatorRegex.for3UppercaseLettersFollowedBy3Digits()),
				new OxygenCalculatorFactory(0.75, 1.10, 1.05));
	}
}
