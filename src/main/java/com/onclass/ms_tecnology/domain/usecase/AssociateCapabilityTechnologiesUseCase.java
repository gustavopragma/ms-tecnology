package com.onclass.ms_tecnology.domain.usecase;

import com.onclass.ms_tecnology.domain.api.AssociateCapabilityTechnologiesServicePort;
import com.onclass.ms_tecnology.domain.exception.BusinessException;
import com.onclass.ms_tecnology.domain.enums.ErrorCode;
import com.onclass.ms_tecnology.domain.spi.TechnologyPersistencePort;
import reactor.core.publisher.Mono;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class AssociateCapabilityTechnologiesUseCase implements AssociateCapabilityTechnologiesServicePort {
    private final TechnologyPersistencePort technologyPersistencePort;

    public AssociateCapabilityTechnologiesUseCase(TechnologyPersistencePort technologyPersistencePort) {
        this.technologyPersistencePort = technologyPersistencePort;
    }

    public Mono<Void> associate(Long capabilityId, List<Long> technologyIds) {
        Set<Long> uniqueIds = new HashSet<>(technologyIds);

        return technologyPersistencePort.findExistingIds(uniqueIds)
            .collect(Collectors.toSet())
            .flatMap(existingIds -> {
                if (existingIds.size() != uniqueIds.size()) {
                    Set<Long> missingIds = new HashSet<>(uniqueIds);
                    missingIds.removeAll(existingIds);
                    return Mono.error(new BusinessException(
                        ErrorCode.TECHNOLOGY_NOT_FOUND,
                        "Technologies not found with ids: " + missingIds
                    ));
                }
                return technologyPersistencePort
                    .associateTechnologiesToCapability(capabilityId, List.copyOf(uniqueIds));
            });
    }
}
