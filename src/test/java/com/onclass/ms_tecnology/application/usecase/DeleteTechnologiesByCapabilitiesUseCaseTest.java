package com.onclass.ms_tecnology.application.usecase;

import com.onclass.ms_tecnology.domain.spi.TechnologyPersistencePort;
import com.onclass.ms_tecnology.domain.usecase.DeleteTechnologiesByCapabilitiesUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DeleteTechnologiesByCapabilitiesUseCaseTest {

    @Mock
    private TechnologyPersistencePort technologyPersistencePort;

    @InjectMocks
    private DeleteTechnologiesByCapabilitiesUseCase deleteTechnologiesByCapabilitiesUseCase;

    @Test
    void deleteTechnologiesSuccess() {
        List<Long> capabilityIds = List.of(10L);

        when(technologyPersistencePort.findTechnologyIdsByCapabilityIds(capabilityIds))
            .thenReturn(Flux.just(1L, 2L));
        when(technologyPersistencePort.deleteAllByCapabilityIds(capabilityIds))
            .thenReturn(Mono.empty());
        when(technologyPersistencePort.countByTechnologyId(1L)).thenReturn(Mono.just(0L));
        when(technologyPersistencePort.countByTechnologyId(2L)).thenReturn(Mono.just(1L));
        when(technologyPersistencePort.deleteAllById(List.of(1L))).thenReturn(Mono.empty());

        StepVerifier.create(deleteTechnologiesByCapabilitiesUseCase.deleteByCapabilityIds(capabilityIds))
            .verifyComplete();

        verify(technologyPersistencePort).deleteAllById(List.of(1L));
    }

    @Test
    void noDeleteTechnologiesWhenHasOtherCapabilityAssociate() {
        List<Long> capabilityIds = List.of(10L);
        when(technologyPersistencePort.findTechnologyIdsByCapabilityIds(capabilityIds))
            .thenReturn(Flux.just(2L));
        when(technologyPersistencePort.deleteAllByCapabilityIds(capabilityIds))
            .thenReturn(Mono.empty());
        when(technologyPersistencePort.countByTechnologyId(2L)).thenReturn(Mono.just(2L));

        StepVerifier.create(deleteTechnologiesByCapabilitiesUseCase.deleteByCapabilityIds(capabilityIds))
            .verifyComplete();

        verify(technologyPersistencePort, never()).deleteAllById(anyList());
    }

    @Test
    void noDeleteWhenCapabilitiesIsEmpty() {
        StepVerifier.create(deleteTechnologiesByCapabilitiesUseCase.deleteByCapabilityIds(List.of()))
            .verifyComplete();

        verify(technologyPersistencePort, never()).findTechnologyIdsByCapabilityIds(anyList());
    }
}
