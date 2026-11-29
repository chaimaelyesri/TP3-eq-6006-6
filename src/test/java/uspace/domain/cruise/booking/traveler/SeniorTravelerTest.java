package uspace.domain.cruise.booking.traveler;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uspace.domain.cruise.booking.traveler.badge.Badge;
import uspace.domain.cruise.oxygen.Oxygen;
import uspace.domain.cruise.sport.Sport;
import uspace.domain.cruise.sport.SportAudience;
import uspace.domain.cruise.sport.SportName;
import uspace.domain.cruise.zeroGravityExperience.ZeroGravityExperience;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SeniorTravelerTest {
	private static final Sport ANY_SPORT_FOR_SENIOR = new Sport(new SportName("Moonlight Yoga"),
			SportAudience.SENIOR);
	private static final TravelerId ANY_ID = new TravelerId();
	private static final TravelerName ANY_NAME = new TravelerName("Bob");
	private static final List<Badge> ANY_BADGES = new ArrayList<>();
	private static final List<Badge> NO_BADGE = new ArrayList<>();
	private static final List<Traveler> ANY_TRAVELERS_IN_BOOKING = List.of();
	private static final Oxygen ANY_OXYGEN_CONSUMPTION_PER_MINUTE = new Oxygen(100);
	private SeniorTraveler seniorTraveler;
	@Mock
	private ZeroGravityExperience zeroGravityExperience;

	@BeforeEach
	void createSeniorTraveler() {
		seniorTraveler = new SeniorTraveler(ANY_ID, ANY_NAME, ANY_BADGES, ANY_OXYGEN_CONSUMPTION_PER_MINUTE);
	}

	@Test
	void whenCreate_thenHasTravelerCategorySenior() {
		TravelerCategory expectedCategory = TravelerCategory.SENIOR;

		TravelerCategory actualCategory = seniorTraveler.getCategory();

		assertEquals(expectedCategory, actualCategory);
	}

	@Test
	void whenBookZeroGravityExperience_thenZeroGravityExperienceIsBooked() {
		seniorTraveler.bookZeroGravityExperience(zeroGravityExperience, ANY_TRAVELERS_IN_BOOKING);

		verify(zeroGravityExperience).book(ANY_ID);
	}

	@Test
	void givenNoZeroGBadge_whenBookZeroGravityExperience_thenEarnZeroGBadge() {
		SeniorTraveler seniorTravelerWithoutBadge = new SeniorTraveler(ANY_ID, ANY_NAME, NO_BADGE,
				ANY_OXYGEN_CONSUMPTION_PER_MINUTE);

		seniorTravelerWithoutBadge.bookZeroGravityExperience(zeroGravityExperience, ANY_TRAVELERS_IN_BOOKING);

		assertTrue(seniorTravelerWithoutBadge.getBadges().contains(Badge.ZERO_G));
	}

	@Test
	void givenZeroGBadge_whenBookZeroGravityExperience_thenDoNotEarnSecondZeroGBadge() {
		List<Badge> badgesWithZeroG = new ArrayList<>(List.of(Badge.ZERO_G));
		SeniorTraveler seniorTravelerWithZeroGBadge = new SeniorTraveler(ANY_ID, ANY_NAME, badgesWithZeroG,
				ANY_OXYGEN_CONSUMPTION_PER_MINUTE);
		int expectedNumberOfZeroGBadges = 1;

		seniorTravelerWithZeroGBadge.bookZeroGravityExperience(zeroGravityExperience, ANY_TRAVELERS_IN_BOOKING);

		int numberOfZeroGBadges = (int) seniorTravelerWithZeroGBadge.getBadges().stream().filter(Badge.ZERO_G::equals)
				.count();
		assertEquals(expectedNumberOfZeroGBadges, numberOfZeroGBadges);
	}

	@Test
	void givenNoStillGotItBadge_whenBookZeroGravityExperience_thenEarnStillGotItBadge() {
		SeniorTraveler seniorTravelerWithoutBadge = new SeniorTraveler(ANY_ID, ANY_NAME, NO_BADGE,
				ANY_OXYGEN_CONSUMPTION_PER_MINUTE);

		seniorTravelerWithoutBadge.bookZeroGravityExperience(zeroGravityExperience, ANY_TRAVELERS_IN_BOOKING);

		assertTrue(seniorTravelerWithoutBadge.getBadges().contains(Badge.STILL_GOT_IT));
	}

	@Test
	void givenStillGotItBadge_whenBookZeroGravityExperience_thenDoNotEarnSecondStillGotItBadge() {
		List<Badge> badgesWithStillGotIt = new ArrayList<>(List.of(Badge.STILL_GOT_IT));
		SeniorTraveler seniorTravelerWithStillGotItBadge = new SeniorTraveler(ANY_ID, ANY_NAME, badgesWithStillGotIt,
				ANY_OXYGEN_CONSUMPTION_PER_MINUTE);
		int expectedNumberOfStillGotItBadges = 1;

		seniorTravelerWithStillGotItBadge.bookZeroGravityExperience(zeroGravityExperience, ANY_TRAVELERS_IN_BOOKING);

		int numberOfStillGotItBadges = (int) seniorTravelerWithStillGotItBadge.getBadges().stream()
				.filter(Badge.STILL_GOT_IT::equals).count();
		assertEquals(expectedNumberOfStillGotItBadges, numberOfStillGotItBadges);
	}

	@Test
	void givenNoSportyBadge_whenBookSport_thenEarnSportyBadge() {
		SeniorTraveler senior = createSeniorWithBadges();

		senior.bookSport(ANY_SPORT_FOR_SENIOR);

		assertEquals(List.of(Badge.SPORTY), senior.getBadges());
	}

	@Test
	void givenSportyBadge_whenBookSport_thenEarnSuperSportyBadge() {
		SeniorTraveler senior = createSeniorWithBadges(Badge.SPORTY);

		senior.bookSport(ANY_SPORT_FOR_SENIOR);

		assertEquals(List.of(Badge.SPORTY, Badge.SUPER_SPORTY), senior.getBadges());
	}

	@Test
	void givenSportyAndSuperSportyBadges_whenBookSport_thenDoNotEarnAnyBadge() {
		SeniorTraveler senior = createSeniorWithBadges(Badge.SPORTY, Badge.SUPER_SPORTY);

		senior.bookSport(ANY_SPORT_FOR_SENIOR);

		assertEquals(List.of(Badge.SPORTY, Badge.SUPER_SPORTY), senior.getBadges());
	}

	private SeniorTraveler createSeniorWithBadges(Badge... badges) {
		return new SeniorTraveler(new TravelerId(), new TravelerName("Bob"), new ArrayList<>(List.of(badges)),
				new Oxygen(100));
	}
}
