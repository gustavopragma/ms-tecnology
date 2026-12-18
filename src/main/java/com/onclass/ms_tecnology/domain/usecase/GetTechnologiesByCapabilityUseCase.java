package com.onclass.ms_tecnology.domain.usecase;

import com.onclass.ms_tecnology.domain.api.GetTechnologiesServicePort;
import com.onclass.ms_tecnology.domain.model.Technology;
import com.onclass.ms_tecnology.domain.spi.TechnologyPersistencePort;
import reactor.core.publisher.Flux;

public class GetTechnologiesByCapabilityUseCase implements GetTechnologiesServicePort {

    private final TechnologyPersistencePort technologyPersistencePort;

    public GetTechnologiesByCapabilityUseCase(TechnologyPersistencePort technologyPersistencePort) {
        this.technologyPersistencePort = technologyPersistencePort;
    }

    public Flux<Technology> getTechnologies(Long capabilityId) {
        return technologyPersistencePort.findAllByCapabilityId(capabilityId);
    }
}
