package uspace.api.cruise.booking.traveler.sportBookingRequest;

import uspace.domain.exceptions.MissingParameterException;

public class SportBookingRequestValidator {
	public void validate(SportBookingRequest sportBookingRequest) {
		if (sportBookingRequest == null || sportBookingRequest.sport == null) {
			throw new MissingParameterException("sport");
		}
	}
}
