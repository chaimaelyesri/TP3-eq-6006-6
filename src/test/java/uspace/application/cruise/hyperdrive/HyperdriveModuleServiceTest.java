package uspace.application.cruise.hyperdrive;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import uspace.application.cruise.hyperdrive.dtos.NewHyperdriveModuleDto;
import uspace.application.utils.dateTimeParser.LocalDateParser;
import uspace.domain.cruise.Cruise;
import uspace.domain.cruise.CruiseId;
import uspace.domain.cruise.CruiseRepository;
import uspace.domain.cruise.exceptions.CruiseNotFoundException;
import uspace.domain.cruise.hyperdrive.HyperdriveStabilityValidator;
import uspace.domain.cruise.hyperdrive.module.HyperdriveModule;
import uspace.domain.cruise.hyperdrive.module.HyperdriveModuleFactory;
import uspace.domain.cruise.hyperdrive.module.exceptions.InvalidHyperdriveModuleException;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HyperdriveModuleServiceTest {

	private static final String ANY_CRUISE_ID = "ANY_CRUISE_ID";
	private static final String ANY_MODULE_ID = "HY-77-V";
	private static final int ANY_POWER_LEVEL = 85;
	private static final int ANY_ACTIVATION_DAYS = 2;
	private static final String ANY_ACTIVATION_DATE = "2085-01-26";
	private static final LocalDate ANY_PARSED_ACTIVATION_DATE = LocalDate.of(2085, 1, 26);
	private static final NewHyperdriveModuleDto NEW_MODULE_DTO = new NewHyperdriveModuleDto(ANY_MODULE_ID,
			ANY_POWER_LEVEL, ANY_ACTIVATION_DAYS, ANY_ACTIVATION_DATE);

	private HyperdriveModuleService service;
	@Mock
	private CruiseRepository cruiseRepositoryMock;
	@Mock
	private HyperdriveStabilityValidator stabilityValidatorMock;
	@Mock
	private HyperdriveModuleFactory moduleFactoryMock;
	@Mock
	private LocalDateParser localDateParserMock;
	@Mock
	private HyperdriveMaintenanceAssembler maintenanceAssemblerMock;
	@Mock
	private Cruise cruiseMock;
	@Mock
	private HyperdriveModule moduleMock;

	@BeforeEach
	void createService() {
		service = new HyperdriveModuleService(cruiseRepositoryMock, stabilityValidatorMock, moduleFactoryMock,
				localDateParserMock, maintenanceAssemblerMock);
	}

	@Test
	void givenNonExistingCruise_whenAddHyperdriveModule_thenThrowCruiseNotFoundException() {
		when(cruiseRepositoryMock.findById(new CruiseId(ANY_CRUISE_ID))).thenReturn(null);

		assertThrows(CruiseNotFoundException.class, () -> service.addHyperdriveModule(ANY_CRUISE_ID, NEW_MODULE_DTO));
	}

	@Test
	void givenModuleNotValidatedByStabilitySystem_whenAddHyperdriveModule_thenThrowInvalidHyperdriveModuleException() {
		givenExistingCruise();
		when(stabilityValidatorMock.isHyperdriveModuleStable(ANY_MODULE_ID)).thenReturn(false);

		assertThrows(InvalidHyperdriveModuleException.class,
				() -> service.addHyperdriveModule(ANY_CRUISE_ID, NEW_MODULE_DTO));
	}

	@Test
	void givenModuleNotValidatedByStabilitySystem_whenAddHyperdriveModule_thenCruiseIsNotSaved() {
		givenExistingCruise();
		when(stabilityValidatorMock.isHyperdriveModuleStable(ANY_MODULE_ID)).thenReturn(false);

		assertThrows(InvalidHyperdriveModuleException.class,
				() -> service.addHyperdriveModule(ANY_CRUISE_ID, NEW_MODULE_DTO));

		verify(cruiseMock, never()).addHyperdriveModule(any());
		verify(cruiseRepositoryMock, never()).save(any());
	}

	@Test
	void givenStableModule_whenAddHyperdriveModule_thenCreatedModuleIsAddedToCruise() {
		givenExistingCruiseAndStableModule();

		service.addHyperdriveModule(ANY_CRUISE_ID, NEW_MODULE_DTO);

		verify(cruiseMock).addHyperdriveModule(moduleMock);
	}

	@Test
	void givenStableModule_whenAddHyperdriveModule_thenCruiseIsSaved() {
		givenExistingCruiseAndStableModule();

		service.addHyperdriveModule(ANY_CRUISE_ID, NEW_MODULE_DTO);

		verify(cruiseRepositoryMock).save(cruiseMock);
	}

	private void givenExistingCruise() {
		when(cruiseRepositoryMock.findById(new CruiseId(ANY_CRUISE_ID))).thenReturn(cruiseMock);
	}

	private void givenExistingCruiseAndStableModule() {
		givenExistingCruise();
		when(stabilityValidatorMock.isHyperdriveModuleStable(ANY_MODULE_ID)).thenReturn(true);
		when(localDateParserMock.parse(ANY_ACTIVATION_DATE)).thenReturn(ANY_PARSED_ACTIVATION_DATE);
		when(moduleFactoryMock.create(ANY_MODULE_ID, ANY_POWER_LEVEL, ANY_ACTIVATION_DAYS,
				ANY_PARSED_ACTIVATION_DATE)).thenReturn(moduleMock);
	}
}
