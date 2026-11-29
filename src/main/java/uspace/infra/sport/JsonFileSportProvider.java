package uspace.infra.sport;

import com.fasterxml.jackson.databind.ObjectMapper;
import uspace.domain.cruise.CruiseId;
import uspace.domain.cruise.sport.Sport;
import uspace.domain.cruise.sport.SportName;
import uspace.domain.cruise.sport.SportProvider;
import uspace.infra.sport.dtos.SportJsonDto;
import uspace.infra.sport.dtos.SportsCatalogJsonDto;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Optional;

public class JsonFileSportProvider implements SportProvider {

	private final String sportsResourcePath;
	private final ObjectMapper objectMapper;
	private final SportJsonAssembler sportJsonAssembler;

	public JsonFileSportProvider(String sportsResourcePath, ObjectMapper objectMapper,
			SportJsonAssembler sportJsonAssembler) {
		this.sportsResourcePath = sportsResourcePath;
		this.objectMapper = objectMapper;
		this.sportJsonAssembler = sportJsonAssembler;
	}

	@Override
	public Optional<Sport> findSport(CruiseId cruiseId, SportName sportName) {
		return readSports().stream().filter(sport -> sportName.toString().equals(sport.name))
				.filter(sport -> isAvailableForCruise(sport, cruiseId)).findFirst().map(sportJsonAssembler::toSport);
	}

	private boolean isAvailableForCruise(SportJsonDto sport, CruiseId cruiseId) {
		return sport.cruises != null && sport.cruises.contains(cruiseId.toString());
	}

	private List<SportJsonDto> readSports() {
		try (InputStream sportsFile = getClass().getResourceAsStream(sportsResourcePath)) {
			if (sportsFile == null) {
				throw new IOException("Sports file not found: " + sportsResourcePath);
			}
			SportsCatalogJsonDto catalog = objectMapper.readValue(sportsFile, SportsCatalogJsonDto.class);
			return catalog.sports == null ? List.of() : catalog.sports;
		} catch (IOException e) {
			throw new UncheckedIOException("Unable to read sports from " + sportsResourcePath, e);
		}
	}
}
