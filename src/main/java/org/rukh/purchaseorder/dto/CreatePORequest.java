package org.rukh.purchaseorder.dto;

import java.time.LocalDate;
import java.util.List;

public class CreatePORequest {

    public Long supplierId;
    public LocalDate expectedDeliveryDate;
    public String notes;
    public String createdBy;
    public List<POItemRequest> items;

}
