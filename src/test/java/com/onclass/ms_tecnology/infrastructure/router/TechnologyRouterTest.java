package com.onclass.ms_tecnology.infrastructure.router;

import com.onclass.ms_tecnology.domain.usecase.AssociateCapabilityTechnologiesUseCase;
import com.onclass.ms_tecnology.domain.usecase.DeleteTechnologiesByCapabilitiesUseCase;
import com.onclass.ms_tecnology.domain.usecase.GetTechnologiesByCapabilityUseCase;
import com.onclass.ms_tecnology.domain.usecase.RegisterTechnologyUseCase;
import com.onclass.ms_tecnology.domain.exception.BusinessException;
import com.onclass.ms_tecnology.domain.enums.ErrorCode;
import com.onclass.ms_tecnology.domain.model.Technology;
import com.onclass.ms_tecnology.infrastructure.entrypoints.rest.TechnologyRouter;
import com.onclass.ms_tecnology.infrastructure.entrypoints.rest.dto.AssociateCapabilityRequestDTO;
import com.onclass.ms_tecnology.infrastructure.entrypoints.rest.dto.DeleteTechnologiesByCapabilitiesRequestDTO;
import com.onclass.ms_tecnology.infrastructure.entrypoints.rest.dto.TechnologyRequestDTO;
import com.onclass.ms_tecnology.infrastructure.entrypoints.rest.mapper.TechnologyDTOMapper;
import com.onclass.ms_tecnology.infrastructure.entrypoints.rest.exceptionHandler.GlobalErrorWebExceptionHandler;
import com.onclass.ms_tecnology.infrastructure.entrypoints.rest.handler.TechnologyHandler;
import com.onclass.ms_tecnology.infrastructure.entrypoints.rest.util.ValidationDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.transaction.reactive.TransactionalOperator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebFluxTest
@Import({
    TechnologyRouter.class,
    TechnologyHandler.class,
    TechnologyDTOMapper.class,
    ValidationDTO.class,
    GlobalErrorWebExceptionHandler.class,
    WebProperties.Resources.class
})
public class TechnologyRouterTest {

    private static final String REGISTER_TECHNOLOGY_PATH = "/api/v1/technologies";
    private static final String ASSOCIATE_CAPABILITY_PATH = "/api/v1/technologies/associate-capability";
    private static final String GET_TECHNOLOGIES_BY_CAPABILITY_ID_PATH = "/api/v1/technologies/by-capability/{capabilityId}";
    private static final String DELETE_BY_CAPABILITIES = "/api/v1/technologies/delete-by-capabilities";

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private RegisterTechnologyUseCase registerTechnologyUseCase;

    @MockitoBean
    private AssociateCapabilityTechnologiesUseCase associateCapabilityTechnologiesUseCase;

    @MockitoBean
    private GetTechnologiesByCapabilityUseCase getTechnologiesByCapabilityUseCase;

    @MockitoBean
    private DeleteTechnologiesByCapabilitiesUseCase deleteTechnologiesByCapabilitiesUseCase;

    @MockitoBean
    private TransactionalOperator transactionalOperator;

    @BeforeEach
    void setUp() {
        when(transactionalOperator.transactional(any(Mono.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void registerTechnologySuccess() {
        TechnologyRequestDTO request = new TechnologyRequestDTO("Java", "Backend programming language");
        Technology savedTechnology = new Technology(1L, "Java", "Backend programming language");

        when(registerTechnologyUseCase.registerTechnology(any(Technology.class)))
            .thenReturn(Mono.just(savedTechnology));

        webTestClient.post()
            .uri(REGISTER_TECHNOLOGY_PATH)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isCreated()
            .expectHeader().contentType(MediaType.APPLICATION_JSON)
            .expectBody()
            .jsonPath("$.id").isEqualTo(1)
            .jsonPath("$.name").isEqualTo("Java")
            .jsonPath("$.description").isEqualTo("Backend programming language");
    }

    @Test
    void error409WhenTechnologyAlreadyExistsException() {
        TechnologyRequestDTO request = new TechnologyRequestDTO("Java", "Backend programming language");

        when(registerTechnologyUseCase.registerTechnology(any(Technology.class)))
            .thenReturn(Mono.error(new BusinessException(ErrorCode.TECHNOLOGY_ALREADY_EXISTS)));

        webTestClient.post()
            .uri(REGISTER_TECHNOLOGY_PATH)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isEqualTo(409)
            .expectBody()
            .jsonPath("$.statusCode").isEqualTo(409)
            .jsonPath("$.code").isEqualTo(ErrorCode.TECHNOLOGY_ALREADY_EXISTS.getCode());
    }

    @Test
    void error400WhenRequestIsInvalid() {
        TechnologyRequestDTO invalidRequest = new TechnologyRequestDTO("", "");

        webTestClient.post()
            .uri(REGISTER_TECHNOLOGY_PATH)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(invalidRequest)
            .exchange()
            .expectStatus().isBadRequest();
    }

    @Test
    void associateCapabilitySuccess() {
        AssociateCapabilityRequestDTO request = new AssociateCapabilityRequestDTO(1L, List.of(1L, 2L, 3L));

        when(associateCapabilityTechnologiesUseCase.associate(1L, List.of(1L, 2L, 3L)))
            .thenReturn(Mono.empty());

        webTestClient.post()
            .uri(ASSOCIATE_CAPABILITY_PATH)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isCreated();
    }

    @Test
    void getTechnologiesByCapabilityIdSuccess() {
        List<Technology> technologies = List.of(
            new Technology(1L, "Java", "Programming language"),
            new Technology(2L, "Spring WebFlux", "Reactive framework")
        );

        when(getTechnologiesByCapabilityUseCase.getTechnologies(1L))
            .thenReturn(Flux.fromIterable(technologies));

        webTestClient.get()
            .uri(GET_TECHNOLOGIES_BY_CAPABILITY_ID_PATH, 1L)
            .exchange()
            .expectStatus().isOk()
            .expectBody()
            .jsonPath("$.length()").isEqualTo(2)
            .jsonPath("$[0].name").isEqualTo("Java")
            .jsonPath("$[1].name").isEqualTo("Spring WebFlux");
    }

    @Test
    void deleteByCapabilitiesSuccess() {
        DeleteTechnologiesByCapabilitiesRequestDTO request =
            new DeleteTechnologiesByCapabilitiesRequestDTO(List.of(1L, 2L));

        when(deleteTechnologiesByCapabilitiesUseCase.deleteByCapabilityIds(List.of(1L, 2L)))
            .thenReturn(Mono.empty());

        webTestClient.post()
            .uri(DELETE_BY_CAPABILITIES)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(request)
            .exchange()
            .expectStatus().isNoContent();
    }
}
