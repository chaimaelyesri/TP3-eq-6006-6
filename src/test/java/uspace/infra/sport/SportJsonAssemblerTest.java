package uspace.infra.sport;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import uspace.domain.cruise.booking.traveler.TravelerCategory;
import uspace.domain.cruise.sport.Sport;
import uspace.domain.cruise.sport.SportName;
import uspace.infra.sport.dtos.SportJsonDto;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SportJsonAssemblerTest {

	private static final String ANY_NAME = "Galactic Surfing";
	private static final List<String> ANY_CRUISES = List.of("JUPITER_MOONS_EXPLORATION_2085");

	private SportJsonAssembler assembler;

	@BeforeEach
	void createAssembler() {
		assembler = new SportJsonAssembler();
	}

	@Test
	void whenToSport_thenSportHasJsonName() {
		Sport sport = assembler.toSport(new SportJsonDto(ANY_NAME, ANY_CRUISES, "ALL"));

		assertEquals(new SportName(ANY_NAME), sport.getName());
	}

	@ParameterizedTest
	@CsvSource({"ADULT, ADULT", "adult, ADULT", "CHILD, CHILD", "Senior, SENIOR"})
	void givenJsonAudienceForOneCategory_whenToSport_thenSportIsBookableByThatCategory(String audience,
			TravelerCategory category) {
		Sport sport = assembler.toSport(new SportJsonDto(ANY_NAME, ANY_CRUISES, audience));

		assertTrue(sport.isBookableBy(category));
	}

	@ParameterizedTest
	@EnumSource(value = TravelerCategory.class, names = {"ADULT", "CHILD", "SENIOR"})
	void givenJsonAudienceAll_whenToSport_thenSportIsBookableByEveryCategory(TravelerCategory category) {
		Sport sport = assembler.toSport(new SportJsonDto(ANY_NAME, ANY_CRUISES, "ALL"));

		assertTrue(sport.isBookableBy(category));
	}

	@ParameterizedTest
	@NullSource
	@ValueSource(strings = {"TEEN", "UNSUPPORTED", "", "EVERYONE"})
	void givenJsonAudienceNotHandledByUspace_whenToSport_thenSportIsNotBookableByAnyCategory(String audience) {
		Sport sport = assembler.toSport(new SportJsonDto(ANY_NAME, ANY_CRUISES, audience));

		assertFalse(sport.isBookableBy(TravelerCategory.ADULT));
		assertFalse(sport.isBookableBy(TravelerCategory.CHILD));
		assertFalse(sport.isBookableBy(TravelerCategory.SENIOR));
	}
}
