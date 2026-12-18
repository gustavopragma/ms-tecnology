package com.onclass.ms_tecnology.domain.api;

import com.onclass.ms_tecnology.domain.model.Technology;
import reactor.core.publisher.Mono;

public interface RegisterTechnologyServicePort {
    Mono<Technology> registerTechnology(Technology technology);
}
