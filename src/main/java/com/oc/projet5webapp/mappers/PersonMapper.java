package com.oc.projet5webapp.mappers;

import com.oc.projet5webapp.dto.PersonRequest;
import com.oc.projet5webapp.model.Person;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PersonMapper {

    Person toPerson(PersonRequest personRequest);

    PersonRequest toPersonRequest(Person person);

}
