package com.informa.api_tareas.mapper;

import com.informa.api_tareas.dto.TareaDTO;
import com.informa.api_tareas.entity.Tarea;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Mapper para convertir entre Tarea y TareaDTO.
 * <p>
 *  Al hacer la conversión de DTO a entidad, se ignora el campo ID para evitar problemas al crear nuevas tareas o modificar existentes .
 */
@Mapper(componentModel = "spring")
public interface TareaMapper {
    @Mapping(target = "id", ignore = true)
    Tarea toEntity(TareaDTO dto);

    TareaDTO toDto(Tarea tarea);
}
