package org.rukh.purchaseorder;

import java.util.List;

import org.rukh.purchaseorder.dto.ApprovalRequest;
import org.rukh.purchaseorder.dto.CreatePORequest;
import org.rukh.purchaseorder.dto.PurchaseOrderDTO;
import org.rukh.purchaseorder.dto.SendPORequest;
import org.rukh.purchaseorder.model.PurchaseOrder;
import org.rukh.purchaseorder.service.PurchaseOrderService;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/po/purchase-orders")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PurchaseOrderResource {

     @Inject
    PurchaseOrderService poService;
    
    @POST
    public Response createPurchaseOrder(CreatePORequest request) {
        PurchaseOrderDTO po = poService.createPurchaseOrder(request);
        
        // Auto-approve if eligible
        if (po.totalAmount.compareTo(new java.math.BigDecimal("50000")) < 0) {
            po = poService.autoApproveIfEligible(po.poId);
        }
        
        return Response.status(Response.Status.CREATED).entity(po).build();
    }
    
    @GET
    public List<PurchaseOrderDTO> getAllPurchaseOrders(
            @QueryParam("status") PurchaseOrder.POStatus status) {
        if (status != null) {
            return poService.getPurchaseOrdersByStatus(status);
        }
        return poService.getAllPurchaseOrders();
    }
    
    @GET
    @Path("/{id}")
    public PurchaseOrderDTO getPurchaseOrder(@PathParam("id") Long id) {
        return poService.getPurchaseOrder(id);
    }
    
    @POST
    @Path("/{id}/approve")
    public PurchaseOrderDTO approvePurchaseOrder(
            @PathParam("id") Long id, 
            ApprovalRequest request) {
        return poService.approvePurchaseOrder(id, request);
    }
    
    @POST
    @Path("/{id}/send")
    public PurchaseOrderDTO sendPurchaseOrder(
            @PathParam("id") Long id, 
            SendPORequest request) {
        return poService.sendPurchaseOrder(id, request);
    }
    
    @POST
    @Path("/{id}/cancel")
    public PurchaseOrderDTO cancelPurchaseOrder(
            @PathParam("id") Long id, 
            @QueryParam("reason") String reason) {
        return poService.cancelPurchaseOrder(id, reason);
    }
    
    @POST
    @Path("/{id}/close")
    public PurchaseOrderDTO closePurchaseOrder(@PathParam("id") Long id) {
        return poService.closePurchaseOrder(id);
    }

}
