package org.rukh.purchaseorder.dto;

import java.math.BigDecimal;

public class GRNItemRequest {

    public Long poItemId;
    public BigDecimal receivedQuantity;
    public BigDecimal damagedQuantity;
    public BigDecimal rejectedQuantity;
    public String remarks;

}
