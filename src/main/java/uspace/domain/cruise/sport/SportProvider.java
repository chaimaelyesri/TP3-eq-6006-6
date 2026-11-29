package uspace.domain.cruise.sport;

import uspace.domain.cruise.CruiseId;

import java.util.Optional;

public interface SportProvider {
	Optional<Sport> findSport(CruiseId cruiseId, SportName sportName);
}
