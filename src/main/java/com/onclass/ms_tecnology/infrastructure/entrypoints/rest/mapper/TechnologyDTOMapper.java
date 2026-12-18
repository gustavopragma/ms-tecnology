package com.onclass.ms_tecnology.infrastructure.entrypoints.rest.mapper;

import com.onclass.ms_tecnology.domain.model.Technology;
import com.onclass.ms_tecnology.infrastructure.entrypoints.rest.dto.TechnologyRequestDTO;
import com.onclass.ms_tecnology.infrastructure.entrypoints.rest.dto.TechnologyResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class TechnologyDTOMapper {
    public Technology toDomain(TechnologyRequestDTO technologyRequestDto) {
        return new Technology(null, technologyRequestDto.getName(), technologyRequestDto.getDescription());
    }

    public TechnologyResponseDTO toResponse(Technology technology) {
        return new TechnologyResponseDTO(technology.getId(), technology.getName(), technology.getDescription());
    }
}
