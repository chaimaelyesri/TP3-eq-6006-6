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
import uspace.domain.cruise.booking.traveler.SeniorTraveler;
import uspace.domain.cruise.booking.traveler.Traveler;
import uspace.domain.cruise.booking.traveler.TravelerId;
import uspace.domain.cruise.booking.traveler.TravelerName;
import uspace.domain.cruise.booking.traveler.badge.Badge;
import uspace.domain.cruise.cabin.CabinAvailabilities;
import uspace.domain.cruise.cabin.CabinAvailabilitiesId;
import uspace.domain.cruise.cabin.CabinType;
import uspace.domain.cruise.crew.Crew;
import uspace.domain.cruise.crew.CrewId;
import uspace.domain.cruise.crew.CrewMemberCollection;
import uspace.domain.cruise.crew.crewMember.employeeId.EmployeeIdValidatorRegex;
import uspace.domain.cruise.dateTime.CruiseDateTime;
import uspace.domain.cruise.hyperdrive.HyperdriveInventory;
import uspace.domain.cruise.hyperdrive.HyperdriveInventoryId;
import uspace.domain.cruise.hyperdrive.module.id.HyperdriveModuleIdValidatorHYStandard;
import uspace.domain.cruise.oxygen.Oxygen;
import uspace.domain.cruise.oxygen.OxygenCalculatorFactory;
import uspace.domain.cruise.sport.Sport;
import uspace.domain.cruise.sport.SportAudience;
import uspace.domain.cruise.sport.SportName;
import uspace.domain.cruise.sport.exceptions.SportAlreadyBookedException;
import uspace.domain.cruise.zeroGravityExperience.ZeroGravityExperience;
import uspace.domain.cruise.zeroGravityExperience.ZeroGravityExperienceId;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class HibernateCruiseRepositorySportBookingTest {

	private static final CruiseId CRUISE_ID = new CruiseId("SPORT_TEST_CRUISE");
	private static final BookingId BOOKING_ID = new BookingId();
	private static final TravelerId TRAVELER_ID = new TravelerId();
	private static final Sport SPORT = new Sport(new SportName("Moonlight Yoga"), SportAudience.SENIOR);
	private static final Sport OTHER_SPORT = new Sport(new SportName("Galactic Surfing"), SportAudience.ALL);

	private HibernateCruiseRepository cruiseRepository;

	@BeforeEach
	void saveCruiseWithSeniorTraveler() {
		cruiseRepository = new HibernateCruiseRepository();
		cruiseRepository.save(createCruiseWithSeniorTraveler());
	}

	@AfterEach
	void tearDownSession() {
		HibernateUtil.shutdown();
	}

	@Test
	void givenTravelerWhoBookedSport_whenFindById_thenBookedSportAndBadgeArePersisted() {
		bookSportAndSave(SPORT);

		Traveler traveler = findTraveler();

		assertTrue(traveler.hasBookedSport(SPORT.getName()));
		assertEquals(List.of(Badge.SPORTY), traveler.getBadges());
	}

	@Test
	void givenTravelerWhoBookedTwoSports_whenFindById_thenBothSportsAndBadgesArePersisted() {
		bookSportAndSave(SPORT);
		bookSportAndSave(OTHER_SPORT);

		Traveler traveler = findTraveler();

		assertTrue(traveler.hasBookedSport(SPORT.getName()));
		assertTrue(traveler.hasBookedSport(OTHER_SPORT.getName()));
		assertEquals(List.of(Badge.SPORTY, Badge.SUPER_SPORTY), traveler.getBadges());
	}

	@Test
	void givenTravelerWhoBookedSport_whenBookSameSportAfterReload_thenThrowSportAlreadyBookedException() {
		bookSportAndSave(SPORT);
		Cruise reloadedCruise = cruiseRepository.findById(CRUISE_ID);

		assertThrows(SportAlreadyBookedException.class, () -> reloadedCruise.bookSport(BOOKING_ID, TRAVELER_ID, SPORT));
	}

	private void bookSportAndSave(Sport sport) {
		Cruise cruise = cruiseRepository.findById(CRUISE_ID);
		cruise.bookSport(BOOKING_ID, TRAVELER_ID, sport);
		cruiseRepository.save(cruise);
	}

	private Traveler findTraveler() {
		return cruiseRepository.findById(CRUISE_ID).findBookingById(BOOKING_ID).getTravelers().get(0);
	}

	private Cruise createCruiseWithSeniorTraveler() {
		CruiseDateTime departure = new CruiseDateTime(LocalDateTime.of(2085, 1, 25, 12, 0));
		CruiseDateTime end = new CruiseDateTime(LocalDateTime.of(2085, 2, 1, 12, 0));
		Traveler senior = new SeniorTraveler(TRAVELER_ID, new TravelerName("Bob"), new ArrayList<>(), new Oxygen(10));
		Booking booking = new Booking(BOOKING_ID, new ArrayList<>(List.of(senior)), CabinType.SUITE,
				new CruiseDateTime(LocalDateTime.of(2084, 4, 8, 12, 30)));
		Map<BookingId, Booking> bookings = new HashMap<>(Map.of(BOOKING_ID, booking));

		return new Cruise(CRUISE_ID, departure, end,
				new CabinAvailabilities(new CabinAvailabilitiesId(), new HashMap<>(Map.of(CabinType.SUITE, 10))),
				new CruiseBookings(new CruiseBookingsId(), bookings),
				new ZeroGravityExperience(new ZeroGravityExperienceId(), 10),
				new HyperdriveInventory(new HyperdriveInventoryId(), new ArrayList<>(),
						new HyperdriveModuleIdValidatorHYStandard()),
				new Crew(new CrewId(), new CrewMemberCollection(new HashMap<>()),
						EmployeeIdValidatorRegex.for3UppercaseLettersFollowedBy3Digits()),
				new OxygenCalculatorFactory(0.75, 1.10, 1.05));
	}
}
