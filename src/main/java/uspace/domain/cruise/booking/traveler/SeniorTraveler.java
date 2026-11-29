package uspace.domain.cruise.booking.traveler;

import jakarta.persistence.Entity;
import uspace.domain.cruise.booking.traveler.badge.Badge;
import uspace.domain.cruise.oxygen.Oxygen;
import uspace.domain.cruise.zeroGravityExperience.ZeroGravityExperience;

import java.util.List;
@Entity
public class SeniorTraveler extends Traveler {

	public SeniorTraveler() {
	}

	public SeniorTraveler(TravelerId id, TravelerName name, List<Badge> badges, Oxygen oxygenConsumptionPerMinute) {
		super(id, name, TravelerCategory.SENIOR, badges, oxygenConsumptionPerMinute);
	}

	@Override
	public void bookZeroGravityExperience(ZeroGravityExperience zeroGravityExperience,
			List<Traveler> travelersInBooking) {
		zeroGravityExperience.book(id);
		earnOneTimeBadge(Badge.ZERO_G);
		earnOneTimeBadge(Badge.STILL_GOT_IT);
	}

	@Override
	protected void earnSportBadge() {
		if (hasBadge(Badge.SPORTY)) {
			earnOneTimeBadge(Badge.SUPER_SPORTY);
		} else {
			earnOneTimeBadge(Badge.SPORTY);
		}
	}

	@Override
	public boolean canAccompagnyChildForZeroGravityExperience(ZeroGravityExperience zeroGravityExperience) {
		return zeroGravityExperience.hasTravelerBooked(id);
	}
}
