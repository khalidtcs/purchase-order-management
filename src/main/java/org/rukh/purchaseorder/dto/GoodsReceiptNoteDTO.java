package org.rukh.purchaseorder.dto;

import java.time.LocalDate;
import java.util.List;

import org.rukh.purchaseorder.model.GoodsReceiptNote;

public class GoodsReceiptNoteDTO {

    public Long grnId;
    public String grnNumber;
    public Long poId;
    public String poNumber;
    public LocalDate receivedDate;
    public String receivedBy;
    public GoodsReceiptNote.QualityStatus qualityCheckStatus;
    public List<GRNItemDTO> items;

}
