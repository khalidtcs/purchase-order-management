package org.rukh.purchaseorder.dto;

import java.math.BigDecimal;

import org.rukh.purchaseorder.model.Supplier;

public class SupplierDTO {

    public Long supplierId;
    public String name;
    public String contactDetails;
    public Supplier.PaymentTerms paymentTerms;
    public Integer leadTimeDays;
    public BigDecimal rating;
    public String gstTaxId;
    public Boolean isActive;

}
