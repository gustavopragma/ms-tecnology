package com.onclass.ms_tecnology.infrastructure.adapters.persistenceadapter.repository;

import com.onclass.ms_tecnology.infrastructure.adapters.persistenceadapter.entity.CapabilityTechnologyEntity;
import com.onclass.ms_tecnology.infrastructure.adapters.persistenceadapter.entity.TechnologyEntity;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

public interface CapabilityTechnologyRepository extends ReactiveCrudRepository<CapabilityTechnologyEntity, Long> {

    @Query(
        "SELECT t.* FROM technologies t " +
        "INNER JOIN capability_technologies ct ON t.id = ct.id_technology " +
        "WHERE ct.id_capability = :capabilityId"
    )
    Flux<TechnologyEntity> findTechnologiesByCapabilityId(Long capabilityId);

    @Query("SELECT id_technology FROM capability_technologies WHERE id_capability IN (:capabilityIds)")
    Flux<Long> findTechnologyIdsByCapabilityIds(List<Long> capabilityIds);

    @Query("SELECT COUNT(*) FROM capability_technologies WHERE id_technology = :technologyId")
    Mono<Long> countByTechnologyId(Long technologyId);

    @Modifying
    @Query("DELETE FROM capability_technologies WHERE id_capability IN (:capabilityIds)")
    Mono<Void> deleteAllByCapabilityIds(List<Long> capabilityIds);
}
