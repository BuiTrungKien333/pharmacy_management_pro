package com.pharmacy.mapper;

import com.pharmacy.dto.response.BatchResponse;
import com.pharmacy.dto.response.InvoiceDTO;
import com.pharmacy.dto.response.MedicineDTO;
import com.pharmacy.entity.Batch;
import com.pharmacy.entity.Invoice;
import com.pharmacy.entity.Medicine;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-15T00:12:45+0700",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.1 (Oracle Corporation)"
)
public class DataMapperImpl implements DataMapper {

    @Override
    public MedicineDTO toDTO(Medicine entity) {
        if ( entity == null ) {
            return null;
        }

        MedicineDTO medicineDTO = new MedicineDTO();

        return medicineDTO;
    }

    @Override
    public Medicine toEntity(MedicineDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Medicine.MedicineBuilder medicine = Medicine.builder();

        return medicine.build();
    }

    @Override
    public List<MedicineDTO> toMedicineDTOs(List<Medicine> entities) {
        if ( entities == null ) {
            return null;
        }

        List<MedicineDTO> list = new ArrayList<MedicineDTO>( entities.size() );
        for ( Medicine medicine : entities ) {
            list.add( toDTO( medicine ) );
        }

        return list;
    }

    @Override
    public InvoiceDTO toDTO(Invoice entity) {
        if ( entity == null ) {
            return null;
        }

        InvoiceDTO invoiceDTO = new InvoiceDTO();

        return invoiceDTO;
    }

    @Override
    public Invoice toEntity(InvoiceDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Invoice invoice = new Invoice();

        return invoice;
    }

    @Override
    public BatchResponse toDTO(Batch entity) {
        if ( entity == null ) {
            return null;
        }

        BatchResponse batchResponse = new BatchResponse();

        return batchResponse;
    }

    @Override
    public Batch toEntity(BatchResponse dto) {
        if ( dto == null ) {
            return null;
        }

        Batch.BatchBuilder batch = Batch.builder();

        return batch.build();
    }
}
