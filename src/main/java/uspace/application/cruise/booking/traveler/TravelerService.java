package uspace.application.cruise.booking.traveler;

import jakarta.inject.Inject;
import uspace.domain.cruise.sport.Sport;
import uspace.domain.cruise.sport.SportName;
import uspace.domain.cruise.sport.SportProvider;
import uspace.domain.cruise.sport.exceptions.SportNotFoundException;
import uspace.application.utils.dateTimeParser.LocalDateTimeParser;
import uspace.domain.cruise.Cruise;
import uspace.domain.cruise.CruiseId;
import uspace.domain.cruise.CruiseRepository;
import uspace.domain.cruise.booking.BookingId;
import uspace.domain.cruise.booking.traveler.TravelerId;
import uspace.domain.cruise.dateTime.CruiseDateTime;
import uspace.domain.cruise.exceptions.CruiseNotFoundException;

import java.time.LocalDateTime;

public class TravelerService {
	private final CruiseRepository cruiseRepository;
	private final LocalDateTimeParser localDateTimeParser;
	private final SportProvider sportProvider;

	@Inject
	public TravelerService(CruiseRepository cruiseRepository, LocalDateTimeParser localDateTimeParser,
			SportProvider sportProvider) {
		this.cruiseRepository = cruiseRepository;
		this.localDateTimeParser = localDateTimeParser;
		this.sportProvider = sportProvider;
	}

	public void bookSport(String cruiseIdStr, String bookingIdStr, String travelerIdStr, String sportNameStr) {
		CruiseId cruiseId = new CruiseId(cruiseIdStr);
		Cruise cruise = findCruise(cruiseId);

		Sport sport = sportProvider.findSport(cruiseId, new SportName(sportNameStr))
				.orElseThrow(SportNotFoundException::new);

		cruise.bookSport(new BookingId(bookingIdStr), new TravelerId(travelerIdStr), sport);

		cruiseRepository.save(cruise);
	}

	public void bookZeroGravityExperience(String cruiseId, String bookingIdStr, String travelerIdStr,
			String experienceBookingDateTime) {
		Cruise cruise = findCruise(new CruiseId(cruiseId));

		LocalDateTime experienceBookingLocalDateTime = localDateTimeParser.parse(experienceBookingDateTime);
		CruiseDateTime experienceCruiseBookingDateTime = new CruiseDateTime(experienceBookingLocalDateTime);

		BookingId bookingId = new BookingId(bookingIdStr);
		TravelerId travelerId = new TravelerId(travelerIdStr);

		cruise.bookZeroGravityExperience(bookingId, travelerId, experienceCruiseBookingDateTime);

		cruiseRepository.save(cruise);
	}

	private Cruise findCruise(CruiseId cruiseId) {
		Cruise cruise = cruiseRepository.findById(cruiseId);
		if (cruise == null) {
			throw new CruiseNotFoundException();
		}
		return cruise;
	}
}
