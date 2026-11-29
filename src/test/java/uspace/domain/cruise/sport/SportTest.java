package uspace.domain.cruise.sport;

import org.junit.jupiter.api.Test;
import uspace.domain.cruise.booking.traveler.TravelerCategory;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SportTest {

	private static final SportName ANY_NAME = new SportName("Orbital Archery");

	@Test
	void givenTravelerCategoryInAudience_whenIsBookableBy_thenReturnTrue() {
		Sport sport = new Sport(ANY_NAME, SportAudience.ADULT);

		assertTrue(sport.isBookableBy(TravelerCategory.ADULT));
	}

	@Test
	void givenTravelerCategoryNotInAudience_whenIsBookableBy_thenReturnFalse() {
		Sport sport = new Sport(ANY_NAME, SportAudience.ADULT);

		assertFalse(sport.isBookableBy(TravelerCategory.CHILD));
	}
}
