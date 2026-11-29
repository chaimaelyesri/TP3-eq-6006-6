package uspace.domain.cruise.booking.traveler;

import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import uspace.domain.cruise.booking.traveler.badge.Badge;
import uspace.domain.cruise.oxygen.Oxygen;
import uspace.domain.cruise.sport.Sport;
import uspace.domain.cruise.sport.SportName;
import uspace.domain.cruise.sport.exceptions.SportAlreadyBookedException;
import uspace.domain.cruise.sport.exceptions.SportNotBookableException;
import uspace.domain.cruise.zeroGravityExperience.ZeroGravityExperience;

import java.util.ArrayList;
import java.util.List;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
public abstract class Traveler {

	@Id
	protected TravelerId id;

	private TravelerName name;

	@Enumerated(EnumType.STRING)
	private TravelerCategory category;

	@ElementCollection(fetch = FetchType.EAGER)
	@Enumerated(EnumType.STRING)
	private List<Badge> badges;

	private Oxygen oxygenConsumptionPerMinute;

	@ElementCollection(fetch = FetchType.EAGER)
	@Fetch(FetchMode.SUBSELECT)
	private List<SportName> bookedSports = new ArrayList<>();

	protected Traveler() {

	}

	protected Traveler(TravelerId id, TravelerName name, TravelerCategory category, List<Badge> badges,
			Oxygen oxygenConsumptionPerMinute) {
		this.id = id;
		this.name = name;
		this.category = category;
		this.badges = badges;
		this.oxygenConsumptionPerMinute = oxygenConsumptionPerMinute;
	}

	public TravelerId getId() {
		return id;
	}

	public TravelerName getName() {
		return name;
	}

	public TravelerCategory getCategory() {
		return category;
	}

	public List<Badge> getBadges() {
		return badges;
	}

	public void bookSport(Sport sport) {
		if (!sport.isBookableBy(category)) {
			throw new SportNotBookableException();
		}

		if (hasBookedSport(sport.getName())) {
			throw new SportAlreadyBookedException();
		}

		bookedSports.add(sport.getName());
		earnSportBadge();
	}

	public boolean hasBookedSport(SportName sportName) {
		return bookedSports.contains(sportName);
	}

	protected abstract void earnSportBadge();

	protected boolean hasBadge(Badge badge) {
		return badges.contains(badge);
	}

	public abstract void bookZeroGravityExperience(ZeroGravityExperience zeroGravityExperience,
			List<Traveler> travelersInBooking);

	public abstract boolean canAccompagnyChildForZeroGravityExperience(ZeroGravityExperience zeroGravityExperience);

	public Oxygen getOxygenConsumptionPerMinute() {
		return oxygenConsumptionPerMinute;
	}

	protected void earnOneTimeBadge(Badge badge) {
		if (!badges.contains(badge)) {
			badges.add(badge);
		}
	}
}
