package org.rukh.purchaseorder;

import java.util.List;

import org.rukh.purchaseorder.model.Invoice;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

@Path("/po/invoices")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class InvoiceResource {

    @GET
    public List<Invoice> getAllInvoices() {
        return Invoice.listAll();
    }
    
    @GET
    @Path("/{id}")
    public Invoice getInvoice(@PathParam("id") Long id) {
        Invoice invoice = Invoice.findById(id);
        if (invoice == null) {
            throw new NotFoundException("Invoice not found");
        }
        return invoice;
    }
    
    @GET
    @Path("/purchase-order/{poId}")
    public List<Invoice> getInvoicesForPO(@PathParam("poId") Long poId) {
        return Invoice.find("purchaseOrder.poId", poId).list();
    }
    
    @PUT
    @Path("/{id}/payment-status")
    @Transactional
    public Invoice updatePaymentStatus(
            @PathParam("id") Long id, 
            @QueryParam("status") Invoice.PaymentStatus status) {
        Invoice invoice = Invoice.findById(id);
        if (invoice == null) {
            throw new NotFoundException("Invoice not found");
        }
        invoice.paymentStatus = status;
        if (status == Invoice.PaymentStatus.PAID) {
            invoice.paymentDate = java.time.LocalDate.now();
        }
        return invoice;
    }

}
