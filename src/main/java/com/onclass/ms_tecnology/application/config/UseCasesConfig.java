package com.onclass.ms_tecnology.application.config;

import com.onclass.ms_tecnology.domain.usecase.AssociateCapabilityTechnologiesUseCase;
import com.onclass.ms_tecnology.domain.usecase.DeleteTechnologiesByCapabilitiesUseCase;
import com.onclass.ms_tecnology.domain.usecase.GetTechnologiesByCapabilityUseCase;
import com.onclass.ms_tecnology.domain.usecase.RegisterTechnologyUseCase;
import com.onclass.ms_tecnology.domain.spi.TechnologyPersistencePort;
import org.springframework.boot.autoconfigure.web.WebProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCasesConfig {

    @Bean
    public RegisterTechnologyUseCase registerTechnologyUseCase(TechnologyPersistencePort technologyPersistencePort) {
        return new RegisterTechnologyUseCase(technologyPersistencePort);
    }

    @Bean
    public AssociateCapabilityTechnologiesUseCase associateCapabilityTechnologiesUseCase(TechnologyPersistencePort technologyPersistencePort) {
        return new AssociateCapabilityTechnologiesUseCase(technologyPersistencePort);
    }

    @Bean
    public GetTechnologiesByCapabilityUseCase getTechnologiesByCapabilityUseCase(TechnologyPersistencePort technologyPersistencePort) {
        return new GetTechnologiesByCapabilityUseCase(technologyPersistencePort);
    }

    @Bean
    public DeleteTechnologiesByCapabilitiesUseCase deleteTechnologiesByCapabilitiesUseCase(TechnologyPersistencePort technologyPersistencePort) {
        return new DeleteTechnologiesByCapabilitiesUseCase(technologyPersistencePort);
    }

    @Bean
    public WebProperties.Resources resources() {
        return new WebProperties.Resources();
    }
}
