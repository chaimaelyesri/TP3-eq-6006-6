package uspace.domain.cruise.sport;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import uspace.domain.cruise.booking.traveler.TravelerCategory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SportAudienceTest {

	@ParameterizedTest
	@EnumSource(value = TravelerCategory.class, names = {"ADULT", "CHILD", "SENIOR"})
	void givenAudienceAll_whenIncludes_thenIncludeEveryTravelerCategory(TravelerCategory category) {
		assertTrue(SportAudience.ALL.includes(category));
	}

	@ParameterizedTest
	@CsvSource({"ADULT, ADULT, true", "ADULT, CHILD, false", "ADULT, SENIOR, false", "CHILD, CHILD, true",
			"CHILD, ADULT, false", "CHILD, SENIOR, false", "SENIOR, SENIOR, true", "SENIOR, ADULT, false",
			"SENIOR, CHILD, false"})
	void givenSpecificAudience_whenIncludes_thenIncludeOnlyMatchingTravelerCategory(SportAudience audience,
			TravelerCategory category, boolean expected) {
		assertEquals(expected, audience.includes(category));
	}

	@ParameterizedTest
	@EnumSource(TravelerCategory.class)
	void givenUnsupportedAudience_whenIncludes_thenIncludeNoTravelerCategory(TravelerCategory category) {
		assertFalse(SportAudience.UNSUPPORTED.includes(category));
	}
}
