package org.rukh.purchaseorder.dto;

import java.math.BigDecimal;

public class GRNItemDTO {

    public Long grnItemId;
    public Long poItemId;
    public String sku;
    public String description;
    public BigDecimal orderedQuantity;
    public BigDecimal receivedQuantity;
    public BigDecimal damagedQuantity;
    public BigDecimal rejectedQuantity;
    public BigDecimal acceptedQuantity;
    public String remarks;
}
