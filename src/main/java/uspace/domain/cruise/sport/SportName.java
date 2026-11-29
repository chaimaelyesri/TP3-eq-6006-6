package uspace.domain.cruise.sport;

import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class SportName {
	private String name;

	public SportName() {
	}

	public SportName(String name) {
		this.name = name;
	}

	@Override
	public String toString() {
		return name;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null || getClass() != obj.getClass()) {
			return false;
		}
		SportName other = (SportName) obj;
		return Objects.equals(name, other.name);
	}

	@Override
	public int hashCode() {
		return Objects.hashCode(name);
	}
}
