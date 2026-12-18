package com.onclass.ms_tecnology.domain.usecase;

import com.onclass.ms_tecnology.domain.api.DeleteTechnologiesServicePort;
import com.onclass.ms_tecnology.domain.spi.TechnologyPersistencePort;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public class DeleteTechnologiesByCapabilitiesUseCase implements DeleteTechnologiesServicePort {
    private final TechnologyPersistencePort technologyPersistencePort;

    public DeleteTechnologiesByCapabilitiesUseCase(TechnologyPersistencePort technologyPersistencePort) {
        this.technologyPersistencePort = technologyPersistencePort;
    }

    public Mono<Void> deleteByCapabilityIds(List<Long> capabilityIds) {
        if (capabilityIds == null || capabilityIds.isEmpty()) {
            return Mono.empty();
        }

        return technologyPersistencePort.findTechnologyIdsByCapabilityIds(capabilityIds)
            .distinct()
            .collectList()
            .flatMap(techIdsCandidateToDelete -> {
                if (techIdsCandidateToDelete.isEmpty()) {
                    return Mono.empty();
                }
                return technologyPersistencePort.deleteAllByCapabilityIds(capabilityIds)
                    .thenMany(Flux.fromIterable(techIdsCandidateToDelete))
                    .filterWhen(technologyId -> technologyPersistencePort.countByTechnologyId(technologyId).map(count -> count == 0))
                    .collectList()
                    .flatMap(deleteTechIds -> {
                        if (deleteTechIds.isEmpty()) {
                            return Mono.empty();
                        }
                        return technologyPersistencePort.deleteAllById(deleteTechIds);
                    });
            });
    }
}
