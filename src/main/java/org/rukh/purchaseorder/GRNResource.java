package org.rukh.purchaseorder;

import java.util.List;

import org.rukh.purchaseorder.dto.CreateGRNRequest;
import org.rukh.purchaseorder.dto.GoodsReceiptNoteDTO;
import org.rukh.purchaseorder.model.GoodsReceiptNote;
import org.rukh.purchaseorder.service.GRNService;

import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/po/grn")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class GRNResource {

    @Inject
    GRNService grnService;
    
    @POST
    public Response createGRN(CreateGRNRequest request) {
        GoodsReceiptNoteDTO grn = grnService.createGRN(request);
        return Response.status(Response.Status.CREATED).entity(grn).build();
    }
    
    @GET
    @Path("/{id}")
    public GoodsReceiptNoteDTO getGRN(@PathParam("id") Long id) {
        return grnService.getGRN(id);
    }
    
    @GET
    @Path("/purchase-order/{poId}")
    public List<GoodsReceiptNoteDTO> getGRNsForPO(@PathParam("poId") Long poId) {
        return grnService.getGRNsForPO(poId);
    }
    
    @PUT
    @Path("/{id}/quality-status")
    public GoodsReceiptNoteDTO updateQualityStatus(
            @PathParam("id") Long id, 
            @QueryParam("status") GoodsReceiptNote.QualityStatus status) {
        return grnService.updateQualityStatus(id, status);
    }

}
