package com.onclass.ms_tecnology.infrastructure.entrypoints.rest.handler;

import com.onclass.ms_tecnology.domain.usecase.AssociateCapabilityTechnologiesUseCase;
import com.onclass.ms_tecnology.domain.usecase.DeleteTechnologiesByCapabilitiesUseCase;
import com.onclass.ms_tecnology.domain.usecase.GetTechnologiesByCapabilityUseCase;
import com.onclass.ms_tecnology.domain.usecase.RegisterTechnologyUseCase;
import com.onclass.ms_tecnology.domain.exception.BusinessException;
import com.onclass.ms_tecnology.domain.enums.ErrorCode;
import com.onclass.ms_tecnology.infrastructure.entrypoints.rest.dto.AssociateCapabilityRequestDTO;
import com.onclass.ms_tecnology.infrastructure.entrypoints.rest.dto.DeleteTechnologiesByCapabilitiesRequestDTO;
import com.onclass.ms_tecnology.infrastructure.entrypoints.rest.dto.TechnologyRequestDTO;
import com.onclass.ms_tecnology.infrastructure.entrypoints.rest.mapper.TechnologyDTOMapper;
import com.onclass.ms_tecnology.infrastructure.entrypoints.rest.util.ValidationDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.transaction.reactive.TransactionalOperator;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class TechnologyHandler {
    private final RegisterTechnologyUseCase registerTechnologyUseCase;
    private final AssociateCapabilityTechnologiesUseCase associateCapabilityTechnologiesUseCase;
    private final GetTechnologiesByCapabilityUseCase getTechnologiesByCapabilityUseCase;
    private final DeleteTechnologiesByCapabilitiesUseCase deleteTechnologiesByCapabilitiesUseCase;
    private final TransactionalOperator transactionalOperator;
    private final TechnologyDTOMapper technologyDtoMapper;
    private final ValidationDTO validationDto;

    public Mono<ServerResponse> register(ServerRequest serverRequest) {
        return serverRequest.bodyToMono(TechnologyRequestDTO.class)
            .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.BODY_IS_REQUIRED)))
            .flatMap(validationDto::validate)
            .map(technologyDtoMapper::toDomain)
            .flatMap(registerTechnologyUseCase::registerTechnology)
            .map(technologyDtoMapper::toResponse)
            .flatMap(responseDto -> ServerResponse
                .status(HttpStatus.CREATED)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(responseDto));
    }

    public Mono<ServerResponse> associateCapability(ServerRequest serverRequest) {
        return serverRequest.bodyToMono(AssociateCapabilityRequestDTO.class)
            .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.BODY_IS_REQUIRED)))
            .flatMap(validationDto::validate)
            .flatMap(associateCapabilityRequestDTO ->
                associateCapabilityTechnologiesUseCase.associate(
                    associateCapabilityRequestDTO.getCapabilityId(),
                    associateCapabilityRequestDTO.getTechnologyIds()
                ))
            .then(ServerResponse.status(HttpStatus.CREATED).build());
    }

    public Mono<ServerResponse> getByCapabilityId(ServerRequest serverRequest) {
        Long capabilityId = Long.valueOf(serverRequest.pathVariable("capabilityId"));
        return getTechnologiesByCapabilityUseCase.getTechnologies(capabilityId)
            .map(technologyDtoMapper::toResponse)
            .collectList()
            .flatMap(technologyResponseDtos ->
                ServerResponse.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(technologyResponseDtos)
            );
    }

    public Mono<ServerResponse> deleteByCapabilities(ServerRequest serverRequest) {
        return serverRequest.bodyToMono(DeleteTechnologiesByCapabilitiesRequestDTO.class)
            .switchIfEmpty(Mono.error(new BusinessException(ErrorCode.BODY_IS_REQUIRED)))
            .flatMap(validationDto::validate)
            .flatMap(requestDto ->
                deleteTechnologiesByCapabilitiesUseCase.deleteByCapabilityIds(requestDto.getCapabilityIds())
                    .as(transactionalOperator::transactional))
            .then(ServerResponse.noContent().build());
    }
}
