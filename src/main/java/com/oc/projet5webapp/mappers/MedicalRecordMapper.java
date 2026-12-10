package com.oc.projet5webapp.mappers;

import com.oc.projet5webapp.dto.MedicalRecordRequest;
import com.oc.projet5webapp.model.MedicalRecord;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MedicalRecordMapper {

    MedicalRecord toMedicalRecord(MedicalRecordRequest medicalRecordRequest);

    MedicalRecordRequest toMedicalRecordRequest(MedicalRecord medicalRecord);

}
