package com.onclass.ms_tecnology.domain.api;

import com.onclass.ms_tecnology.domain.model.Technology;
import reactor.core.publisher.Flux;

public interface GetTechnologiesServicePort {
    Flux<Technology> getTechnologies(Long capabilityId);
}
