package org.rukh.purchaseorder.dto;

import java.math.BigDecimal;

public class POItemDTO {

    public Long poItemId;
    public String sku;
    public String description;
    public BigDecimal orderedQuantity;
    public BigDecimal unitPrice;
    public BigDecimal tax;
    public BigDecimal lineTotal;
    public BigDecimal receivedQuantity;
    public BigDecimal pendingQuantity;

}
