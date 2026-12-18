package com.onclass.ms_tecnology.infrastructure.adapters.persistenceadapter.repository;

import com.onclass.ms_tecnology.infrastructure.adapters.persistenceadapter.entity.TechnologyEntity;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;

public interface TechnologyRepository extends ReactiveCrudRepository<TechnologyEntity, Long> {
    Mono<Boolean> existsByNameIgnoreCase(String name);

    @Query("SELECT id FROM technologies WHERE id IN (:ids)")
    Flux<Long> findExistingIds(Collection<Long> ids);
}
