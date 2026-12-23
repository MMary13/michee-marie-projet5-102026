package com.oc.projet5webapp.mappers;

import com.oc.projet5webapp.dto.FireStationRequest;
import com.oc.projet5webapp.model.FireStation;
import org.mapstruct.Mapper;

/**
 * Maps between {@link FireStation} entities and {@link FireStationRequest} DTOs.
 */
@Mapper(componentModel = "spring")
public interface FireStationMapper {

    FireStation toFireStation(FireStationRequest fireStationRequest);

    FireStationRequest toFireStationRequest(FireStation fireStation);

}
