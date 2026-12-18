package com.onclass.ms_tecnology.application.usecase;

import com.onclass.ms_tecnology.domain.exception.BusinessException;
import com.onclass.ms_tecnology.domain.enums.ErrorCode;
import com.onclass.ms_tecnology.domain.model.Technology;
import com.onclass.ms_tecnology.domain.spi.TechnologyPersistencePort;

import com.onclass.ms_tecnology.domain.usecase.RegisterTechnologyUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class RegisterTechnologyUseCaseTest {

    @Mock
    private TechnologyPersistencePort technologyPersistencePort;

    @InjectMocks
    private RegisterTechnologyUseCase useCase;

    @Test
    void registerTechnologySuccess() {
        Technology request = new Technology(null, "Java", "Object programming language");
        Technology saved = new Technology(1L, "Java", "Object programming language");

        when(technologyPersistencePort.existsByName("Java")).thenReturn(Mono.just(false));
        when(technologyPersistencePort.save(any(Technology.class))).thenReturn(Mono.just(saved));

        StepVerifier.create(useCase.registerTechnology(request))
            .expectNextMatches(t -> t.getId().equals(1L) && t.getName().equals("Java"))
            .verifyComplete();

        verify(technologyPersistencePort).save(any(Technology.class));
    }

    @Test
    void registerTechnologyFailsWhenNameAlreadyExists() {
        Technology request = new Technology(null, "Java", "Valid description");

        when(technologyPersistencePort.existsByName("Java")).thenReturn(Mono.just(true));

        StepVerifier.create(useCase.registerTechnology(request))
            .expectErrorMatches(ex -> ex instanceof BusinessException &&
                ((BusinessException) ex).getErrorCode().equals(ErrorCode.TECHNOLOGY_ALREADY_EXISTS))
            .verify();

        verify(technologyPersistencePort, never()).save(any());
    }
}
