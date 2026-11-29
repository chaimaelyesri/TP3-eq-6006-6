package uspace.infra.sport.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SportJsonDto {
	public String name;
	public List<String> cruises;
	public String audience;

	public SportJsonDto() {
	}

	public SportJsonDto(String name, List<String> cruises, String audience) {
		this.name = name;
		this.cruises = cruises;
		this.audience = audience;
	}
}
