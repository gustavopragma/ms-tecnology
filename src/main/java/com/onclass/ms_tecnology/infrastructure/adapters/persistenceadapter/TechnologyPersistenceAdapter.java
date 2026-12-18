package com.onclass.ms_tecnology.infrastructure.adapters.persistenceadapter;

import com.onclass.ms_tecnology.domain.model.Technology;
import com.onclass.ms_tecnology.domain.spi.TechnologyPersistencePort;
import com.onclass.ms_tecnology.infrastructure.adapters.persistenceadapter.entity.CapabilityTechnologyEntity;
import com.onclass.ms_tecnology.infrastructure.adapters.persistenceadapter.mapper.TechnologyEntityMapper;
import com.onclass.ms_tecnology.infrastructure.adapters.persistenceadapter.repository.CapabilityTechnologyRepository;
import com.onclass.ms_tecnology.infrastructure.adapters.persistenceadapter.repository.TechnologyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Collection;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TechnologyPersistenceAdapter implements TechnologyPersistencePort {
    private final TechnologyRepository technologyRepository;
    private final CapabilityTechnologyRepository capabilityTechnologyRepository;
    private final TechnologyEntityMapper technologyEntityMapper;

    @Override
    public Mono<Technology> save(Technology technology) {
        return technologyRepository.save(technologyEntityMapper.toEntity(technology))
            .map(technologyEntityMapper::toDomain);
    }

    @Override
    public Mono<Boolean> existsByName(String name) {
        return technologyRepository.existsByNameIgnoreCase(name);
    }

    @Override
    public Flux<Long> findExistingIds(Collection<Long> technologyIds) {
        return technologyRepository.findExistingIds(technologyIds);
    }

    @Override
    public Mono<Void> associateTechnologiesToCapability(Long capabilityId, List<Long> technologyIds) {
        List<CapabilityTechnologyEntity> entities = technologyIds.stream()
            .map(techId -> new CapabilityTechnologyEntity(null, capabilityId,  techId))
            .toList();

        return capabilityTechnologyRepository.saveAll(entities).then();
    }

    @Override
    public Flux<Technology> findAllByCapabilityId(Long capabilityId) {
        return capabilityTechnologyRepository
            .findTechnologiesByCapabilityId(capabilityId)
            .map(technologyEntityMapper::toDomain);
    }

    @Override
    public Flux<Long> findTechnologyIdsByCapabilityIds(List<Long> capabilityIds) {
        return capabilityTechnologyRepository.findTechnologyIdsByCapabilityIds(capabilityIds);
    }

    @Override
    public Mono<Void> deleteAllByCapabilityIds(List<Long> capabilityIds) {
        return capabilityTechnologyRepository.deleteAllByCapabilityIds(capabilityIds);
    }

    @Override
    public Mono<Long> countByTechnologyId(Long technologyId) {
        return capabilityTechnologyRepository.countByTechnologyId(technologyId);
    }

    @Override
    public Mono<Void> deleteAllById(List<Long> ids) {
        return technologyRepository.deleteAllById(ids);
    }
}
