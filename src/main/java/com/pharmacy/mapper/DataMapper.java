package com.pharmacy.mapper;

import com.pharmacy.dto.response.BatchResponse;
import com.pharmacy.dto.response.InvoiceDTO;
import com.pharmacy.dto.response.MedicineDTO;
import com.pharmacy.entity.Batch;
import com.pharmacy.entity.Invoice;
import com.pharmacy.entity.Medicine;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface DataMapper {
    DataMapper INSTANCE = Mappers.getMapper(DataMapper.class);

    MedicineDTO toDTO(Medicine entity);
    Medicine toEntity(MedicineDTO dto);
    List<MedicineDTO> toMedicineDTOs(List<Medicine> entities);

    InvoiceDTO toDTO(Invoice entity);
    Invoice toEntity(InvoiceDTO dto);

    BatchResponse toDTO(Batch entity);
    Batch toEntity(BatchResponse dto);
}
