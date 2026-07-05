package com.hky.product.util;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class GenericMapper {

    @Autowired
    private final ModelMapper modelMapper;

    public GenericMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    // Entity -> DTO
    public <D, T> D mapToDto(T entity, Class<D> dtoClass) {
        return modelMapper.map(entity, dtoClass);
    }

    // DTO -> Entity
    public <T, D> T mapToEntity(D dto, Class<T> entityClass) {
        return modelMapper.map(dto, entityClass);
    }

    // List Entity -> List DTO
    public <D, T> List<D> mapListToDto(List<T> entityList, Class<D> dtoClass) {
        return entityList.stream()
                .map(element -> modelMapper.map(element, dtoClass))
                .collect(Collectors.toList());
    }

    // List DTO -> List Entity
    public <T, D> List<T> mapListToEntity(List<D> dtoList, Class<T> entityClass) {
        return dtoList.stream()
                .map(element -> modelMapper.map(element, entityClass))
                .collect(Collectors.toList());
    }
}
