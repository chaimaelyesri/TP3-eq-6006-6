package uspace.domain.account;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HomePlanetNameTest {

	@ParameterizedTest
	@ValueSource(strings = {"Earth", "EARTH", "earth", "eArTh"})
	void givenEarthWithAnyCase_whenIsEarth_thenReturnTrue(String earthName) {
		HomePlanetName homePlanetName = new HomePlanetName(earthName);

		assertTrue(homePlanetName.isEarth());
	}

	@ParameterizedTest
	@ValueSource(strings = {"Mars", "Earth2", "Ear th", " Earth"})
	void givenOtherPlanet_whenIsEarth_thenReturnFalse(String otherPlanetName) {
		HomePlanetName homePlanetName = new HomePlanetName(otherPlanetName);

		assertFalse(homePlanetName.isEarth());
	}
}
