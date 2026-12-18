package com.onclass.ms_tecnology.domain.usecase;

import com.onclass.ms_tecnology.domain.api.RegisterTechnologyServicePort;
import com.onclass.ms_tecnology.domain.exception.BusinessException;
import com.onclass.ms_tecnology.domain.enums.ErrorCode;
import com.onclass.ms_tecnology.domain.model.Technology;
import com.onclass.ms_tecnology.domain.spi.TechnologyPersistencePort;
import reactor.core.publisher.Mono;

public class RegisterTechnologyUseCase implements RegisterTechnologyServicePort {

    private final TechnologyPersistencePort technologyPersistencePort;

    public RegisterTechnologyUseCase(TechnologyPersistencePort technologyPersistencePort) {
        this.technologyPersistencePort = technologyPersistencePort;
    }

    public Mono<Technology> registerTechnology(Technology technology) {
        return technologyPersistencePort.existsByName(technology.getName())
            .flatMap(exists -> {
                if(exists) {
                    return Mono.error(new BusinessException(ErrorCode.TECHNOLOGY_ALREADY_EXISTS));
                }
                return technologyPersistencePort.save(technology);
            });
    }
}
