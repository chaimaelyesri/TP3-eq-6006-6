package uspace.infra.sport;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import uspace.domain.cruise.CruiseId;
import uspace.domain.cruise.booking.traveler.TravelerCategory;
import uspace.domain.cruise.sport.Sport;
import uspace.domain.cruise.sport.SportName;

import java.io.UncheckedIOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class JsonFileSportProviderTest {

	private static final String TEST_SPORTS_FILE = "/data/sports-test.json";
	private static final String APPLICATION_SPORTS_FILE = "/data/sports.json";
	private static final CruiseId TEST_CRUISE = new CruiseId("TEST_CRUISE");
	private static final SportName ADULT_SPORT_IN_TEST_CRUISE = new SportName("Orbital Archery");
	private static final SportName TEEN_SPORT_IN_TEST_CRUISE = new SportName("Space Parkour");
	private static final SportName SPORT_ONLY_IN_OTHER_CRUISE = new SportName("Solar Sail Racing");

	private final JsonFileSportProvider sportProvider = createProvider(TEST_SPORTS_FILE);

	@Test
	void givenSportAvailableForCruise_whenFindSport_thenReturnSportWithItsNameAndAudience() {
		Optional<Sport> sport = sportProvider.findSport(TEST_CRUISE, ADULT_SPORT_IN_TEST_CRUISE);

		assertTrue(sport.isPresent());
		assertEquals(ADULT_SPORT_IN_TEST_CRUISE, sport.get().getName());
		assertTrue(sport.get().isBookableBy(TravelerCategory.ADULT));
		assertFalse(sport.get().isBookableBy(TravelerCategory.CHILD));
	}

	@Test
	void givenSportWithAudienceNotHandledByUspace_whenFindSport_thenReturnSportNotBookableByAnyone() {
		Optional<Sport> sport = sportProvider.findSport(TEST_CRUISE, TEEN_SPORT_IN_TEST_CRUISE);

		assertTrue(sport.isPresent());
		assertFalse(sport.get().isBookableBy(TravelerCategory.ADULT));
	}

	@Test
	void givenSportOnlyAvailableForAnotherCruise_whenFindSport_thenReturnEmpty() {
		Optional<Sport> sport = sportProvider.findSport(TEST_CRUISE, SPORT_ONLY_IN_OTHER_CRUISE);

		assertTrue(sport.isEmpty());
	}

	@Test
	void givenUnknownSport_whenFindSport_thenReturnEmpty() {
		Optional<Sport> sport = sportProvider.findSport(TEST_CRUISE, new SportName("Unknown Sport"));

		assertTrue(sport.isEmpty());
	}

	@Test
	void givenSportNameWithDifferentCase_whenFindSport_thenReturnEmpty() {
		Optional<Sport> sport = sportProvider.findSport(TEST_CRUISE, new SportName("orbital archery"));

		assertTrue(sport.isEmpty());
	}

	@Test
	void givenMissingSportsFile_whenFindSport_thenThrowUncheckedIOException() {
		JsonFileSportProvider providerWithMissingFile = createProvider("/data/missing.json");

		assertThrows(UncheckedIOException.class,
				() -> providerWithMissingFile.findSport(TEST_CRUISE, ADULT_SPORT_IN_TEST_CRUISE));
	}

	@Test
	void givenApplicationSportsFile_whenFindSportOfDefaultCruise_thenReturnSport() {
		JsonFileSportProvider applicationProvider = createProvider(APPLICATION_SPORTS_FILE);

		Optional<Sport> sport = applicationProvider.findSport(new CruiseId("JUPITER_MOONS_EXPLORATION_2085"),
				new SportName("Galactic Surfing"));

		assertTrue(sport.isPresent());
	}

	private static JsonFileSportProvider createProvider(String sportsFile) {
		return new JsonFileSportProvider(sportsFile, new ObjectMapper(), new SportJsonAssembler());
	}
}
