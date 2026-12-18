package com.onclass.ms_tecnology.domain.api;

import reactor.core.publisher.Mono;

import java.util.List;

public interface DeleteTechnologiesServicePort {
    Mono<Void> deleteByCapabilityIds(List<Long> capabilityIds);
}
