package org.rukh.purchaseorder.dto;

import java.math.BigDecimal;

public class POItemRequest {

    public String sku;
    public String description;
    public BigDecimal orderedQuantity;
    public BigDecimal unitPrice;
    public BigDecimal tax;

}
