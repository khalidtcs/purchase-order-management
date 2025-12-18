package org.rukh.purchaseorder.dto;

import java.time.LocalDate;
import java.util.List;

public class CreateGRNRequest {

    public Long poId;
    public LocalDate receivedDate;
    public String receivedBy;
    public List<GRNItemRequest> items;

}
