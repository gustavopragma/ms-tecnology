package com.onclass.ms_tecnology.domain.api;

import reactor.core.publisher.Mono;

import java.util.List;

public interface AssociateCapabilityTechnologiesServicePort {
    Mono<Void> associate(Long capabilityId, List<Long> technologyIds);
}
