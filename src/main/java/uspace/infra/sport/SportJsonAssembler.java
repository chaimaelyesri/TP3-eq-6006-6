package uspace.infra.sport;

import uspace.domain.cruise.sport.Sport;
import uspace.domain.cruise.sport.SportAudience;
import uspace.domain.cruise.sport.SportName;
import uspace.infra.sport.dtos.SportJsonDto;

import java.util.Arrays;

public class SportJsonAssembler {

	public Sport toSport(SportJsonDto sportJsonDto) {
		return new Sport(new SportName(sportJsonDto.name), toAudience(sportJsonDto.audience));
	}

	private SportAudience toAudience(String audience) {
		return Arrays.stream(SportAudience.values()).filter(sportAudience -> sportAudience != SportAudience.UNSUPPORTED)
				.filter(sportAudience -> sportAudience.name().equalsIgnoreCase(audience)).findFirst()
				.orElse(SportAudience.UNSUPPORTED);
	}
}
