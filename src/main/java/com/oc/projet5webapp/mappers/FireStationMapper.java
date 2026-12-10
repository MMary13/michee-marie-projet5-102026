package com.oc.projet5webapp.mappers;

import com.oc.projet5webapp.dto.FireStationRequest;
import com.oc.projet5webapp.model.FireStation;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface FireStationMapper {

    FireStation toFireStation(FireStationRequest fireStationRequest);

    FireStationRequest toFireStationRequest(FireStation fireStation);

}
