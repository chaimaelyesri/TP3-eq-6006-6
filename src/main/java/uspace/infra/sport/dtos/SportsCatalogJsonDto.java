package uspace.infra.sport.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SportsCatalogJsonDto {
	public List<SportJsonDto> sports;
}
