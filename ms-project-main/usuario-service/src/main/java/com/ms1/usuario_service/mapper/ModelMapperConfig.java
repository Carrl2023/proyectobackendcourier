package com.ms1.usuario_service.mapper;

import com.ms1.usuario_service.dto.request.CreateUserRequest;
import com.ms1.usuario_service.entity.UserEntity;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ModelMapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper modelMapper = new ModelMapper();

        modelMapper.getConfiguration().setMatchingStrategy(MatchingStrategies.STRICT);

      //  modelMapper.createTypeMap(UserEntity.class, CreateUserRequest.class);
      // modelMapper.createTypeMap(CreateUserRequest.class, UserEntity.class);



        return modelMapper;
    }
}
