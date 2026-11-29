package uspace.domain.cruise.booking.traveler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uspace.domain.cruise.booking.traveler.badge.Badge;
import uspace.domain.cruise.oxygen.Oxygen;
import uspace.domain.cruise.sport.exceptions.SportAlreadyBookedException;
import uspace.domain.cruise.sport.exceptions.SportNotBookableException;
import uspace.domain.cruise.sport.Sport;
import uspace.domain.cruise.sport.SportAudience;
import uspace.domain.cruise.sport.SportName;
import uspace.domain.cruise.zeroGravityExperience.ZeroGravityExperience;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class AdultTravelerTest {
	private static final Sport ANY_SPORT_FOR_ALL = new Sport(new SportName("Galactic Surfing"), SportAudience.ALL);
	private static final Sport ANY_SPORT_FOR_ADULT = new Sport(new SportName("Orbital Archery"), SportAudience.ADULT);
	private static final Sport ANY_SPORT_FOR_CHILD = new Sport(new SportName("Meteor Dodgeball"),
			SportAudience.CHILD);
	private static final TravelerId ANY_ID = new TravelerId();
	private static final TravelerName ANY_NAME = new TravelerName("Bob");
	private static final List<Badge> ANY_BADGES = new ArrayList<>();
	private static final List<Traveler> ANY_TRAVELERS_IN_BOOKING = List.of();
	private static final Oxygen ANY_OXYGEN_CONSUMPTION_PER_MINUTE = new Oxygen(100);
	private AdultTraveler adultTraveler;
	@Mock
	private ZeroGravityExperience zeroGravityExperience;

	@BeforeEach
	void createAdultTraveler() {
		adultTraveler = new AdultTraveler(ANY_ID, ANY_NAME, ANY_BADGES, ANY_OXYGEN_CONSUMPTION_PER_MINUTE);
	}

	@Test
	void whenCreate_thenHasTravelerCategoryAdult() {
		TravelerCategory expectedCategory = TravelerCategory.ADULT;

		TravelerCategory actualCategory = adultTraveler.getCategory();

		assertEquals(expectedCategory, actualCategory);
	}

	@Test
	void whenBookZeroGravityExperience_thenZeroGravityExperienceIsBooked() {
		adultTraveler.bookZeroGravityExperience(zeroGravityExperience, ANY_TRAVELERS_IN_BOOKING);

		verify(zeroGravityExperience).book(ANY_ID);
	}

	@Test
	void givenNoZeroGBadge_whenBookZeroGravityExperience_thenEarnZeroGBadge() {
		List<Badge> noBadge = new ArrayList<>();
		AdultTraveler adultTravelerWithoutBadge = new AdultTraveler(ANY_ID, ANY_NAME, noBadge,
				ANY_OXYGEN_CONSUMPTION_PER_MINUTE);

		adultTravelerWithoutBadge.bookZeroGravityExperience(zeroGravityExperience, ANY_TRAVELERS_IN_BOOKING);

		assertTrue(adultTravelerWithoutBadge.getBadges().contains(Badge.ZERO_G));
	}

	@Test
	void givenZeroGBadge_whenBookZeroGravityExperience_thenDoNotEarnSecondZeroGBadge() {
		List<Badge> badgesWithZeroG = List.of(Badge.ZERO_G);
		AdultTraveler adultTravelerWithZeroGBadge = new AdultTraveler(ANY_ID, ANY_NAME, badgesWithZeroG,
				ANY_OXYGEN_CONSUMPTION_PER_MINUTE);
		int expectedNumberOfZeroGBadges = 1;

		adultTravelerWithZeroGBadge.bookZeroGravityExperience(zeroGravityExperience, ANY_TRAVELERS_IN_BOOKING);

		int numberOfZeroGBadges = (int) adultTravelerWithZeroGBadge.getBadges().stream().filter(Badge.ZERO_G::equals)
				.count();
		assertEquals(expectedNumberOfZeroGBadges, numberOfZeroGBadges);
	}

	@Test
	void givenSportForAdult_whenBookSport_thenSportIsBooked() {
		AdultTraveler adult = createAdultWithBadges();

		adult.bookSport(ANY_SPORT_FOR_ADULT);

		assertTrue(adult.hasBookedSport(ANY_SPORT_FOR_ADULT.getName()));
	}

	@Test
	void givenSportForAll_whenBookSport_thenSportIsBooked() {
		AdultTraveler adult = createAdultWithBadges();

		adult.bookSport(ANY_SPORT_FOR_ALL);

		assertTrue(adult.hasBookedSport(ANY_SPORT_FOR_ALL.getName()));
	}

	@Test
	void givenSportNotForAdult_whenBookSport_thenThrowSportNotBookableException() {
		AdultTraveler adult = createAdultWithBadges();

		assertThrows(SportNotBookableException.class,
				() -> adult.bookSport(ANY_SPORT_FOR_CHILD));
	}

	@Test
	void givenSportNotForAdult_whenBookSport_thenSportIsNotBookedAndNoBadgeIsEarned() {
		AdultTraveler adult = createAdultWithBadges();

		assertThrows(SportNotBookableException.class,
				() -> adult.bookSport(ANY_SPORT_FOR_CHILD));

		assertFalse(adult.hasBookedSport(ANY_SPORT_FOR_CHILD.getName()));
		assertTrue(adult.getBadges().isEmpty());
	}

	@Test
	void givenSportAlreadyBooked_whenBookSport_thenThrowSportAlreadyBookedException() {
		AdultTraveler adult = createAdultWithBadges();
		adult.bookSport(ANY_SPORT_FOR_ALL);

		assertThrows(SportAlreadyBookedException.class,
				() -> adult.bookSport(ANY_SPORT_FOR_ALL));
	}

	@Test
	void givenNoSportyBadge_whenBookSport_thenEarnSportyBadge() {
		AdultTraveler adult = createAdultWithBadges();

		adult.bookSport(ANY_SPORT_FOR_ALL);

		assertEquals(List.of(Badge.SPORTY), adult.getBadges());
	}

	@Test
	void givenSportyBadge_whenBookSport_thenDoNotEarnAnyBadge() {
		AdultTraveler adult = createAdultWithBadges(Badge.SPORTY);

		adult.bookSport(ANY_SPORT_FOR_ALL);

		assertEquals(List.of(Badge.SPORTY), adult.getBadges());
	}

	private AdultTraveler createAdultWithBadges(Badge... badges) {
		return new AdultTraveler(new TravelerId(), new TravelerName("Alice"), new ArrayList<>(List.of(badges)),
				new Oxygen(100));
	}
}
