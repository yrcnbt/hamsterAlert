package com.example.hamsteralert.mapper;

import com.example.hamsteralert.dto.HamsterResponseOneTicketDto;
import com.example.hamsteralert.model.Futoi;
import org.mapstruct.Mapper;

@Mapper
public interface HamsterFutoiMapper {
    HamsterResponseOneTicketDto toResponse(Futoi source);
}
