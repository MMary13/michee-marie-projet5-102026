package com.oc.projet5webapp.mappers;

import com.oc.projet5webapp.dto.PersonRequest;
import com.oc.projet5webapp.model.Person;
import org.mapstruct.Mapper;

/**
 * Maps between {@link Person} entities and {@link PersonRequest} DTOs.
 */
@Mapper(componentModel = "spring")
public interface PersonMapper {

    Person toPerson(PersonRequest personRequest);

    PersonRequest toPersonRequest(Person person);

}
