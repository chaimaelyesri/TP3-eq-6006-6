package uspace.domain.cruise.sport;

import uspace.domain.cruise.booking.traveler.TravelerCategory;

public class Sport {
	private final SportName name;
	private final SportAudience audience;

	public Sport(SportName name, SportAudience audience) {
		this.name = name;
		this.audience = audience;
	}

	public SportName getName() {
		return name;
	}

	public boolean isBookableBy(TravelerCategory travelerCategory) {
		return audience.includes(travelerCategory);
	}
}
