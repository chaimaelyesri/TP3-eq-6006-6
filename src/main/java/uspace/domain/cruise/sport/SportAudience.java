package uspace.domain.cruise.sport;

import uspace.domain.cruise.booking.traveler.TravelerCategory;

import java.util.Set;

public enum SportAudience {
	ALL(Set.of(TravelerCategory.ADULT, TravelerCategory.CHILD, TravelerCategory.SENIOR)),
	ADULT(Set.of(TravelerCategory.ADULT)),
	CHILD(Set.of(TravelerCategory.CHILD)),
	SENIOR(Set.of(TravelerCategory.SENIOR)),
	UNSUPPORTED(Set.of());

	private final Set<TravelerCategory> includedCategories;

	SportAudience(Set<TravelerCategory> includedCategories) {
		this.includedCategories = includedCategories;
	}

	public boolean includes(TravelerCategory travelerCategory) {
		return includedCategories.contains(travelerCategory);
	}
}
