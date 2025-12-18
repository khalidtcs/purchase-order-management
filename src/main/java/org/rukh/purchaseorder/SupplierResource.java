package org.rukh.purchaseorder;

import java.util.List;
import java.util.stream.Collectors;

import org.rukh.purchaseorder.dto.SupplierDTO;
import org.rukh.purchaseorder.model.Supplier;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Response;

@Path("/po/suppliers")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SupplierResource {

     @GET
    public List<SupplierDTO> getAllSuppliers() {
        return Supplier.<Supplier>listAll().stream()
            .map(this::toDTO)
            .collect(Collectors.toList());
    }
    
    @GET
    @Path("/{id}")
    public SupplierDTO getSupplier(@PathParam("id") Long id) {
        Supplier supplier = Supplier.findById(id);
        if (supplier == null) {
            throw new NotFoundException("Supplier not found");
        }
        return toDTO(supplier);
    }
    
    @POST
    @Transactional
    public Response createSupplier(SupplierDTO dto) {
        Supplier supplier = new Supplier();
        supplier.name = dto.name;
        supplier.contactDetails = dto.contactDetails;
        supplier.paymentTerms = dto.paymentTerms;
        supplier.leadTimeDays = dto.leadTimeDays;
        supplier.rating = dto.rating;
        supplier.gstTaxId = dto.gstTaxId;
        supplier.persist();
        return Response.status(Response.Status.CREATED).entity(toDTO(supplier)).build();
    }
    
    @PUT
    @Path("/{id}")
    @Transactional
    public SupplierDTO updateSupplier(@PathParam("id") Long id, SupplierDTO dto) {
        Supplier supplier = Supplier.findById(id);
        if (supplier == null) {
            throw new NotFoundException("Supplier not found");
        }
        supplier.name = dto.name;
        supplier.contactDetails = dto.contactDetails;
        supplier.paymentTerms = dto.paymentTerms;
        supplier.leadTimeDays = dto.leadTimeDays;
        supplier.rating = dto.rating;
        supplier.gstTaxId = dto.gstTaxId;
        supplier.isActive = dto.isActive;
        return toDTO(supplier);
    }
    
    @DELETE
    @Path("/{id}")
    @Transactional
    public Response deactivateSupplier(@PathParam("id") Long id) {
        Supplier supplier = Supplier.findById(id);
        if (supplier == null) {
            throw new NotFoundException("Supplier not found");
        }
        supplier.isActive = false;
        return Response.noContent().build();
    }
    
    private SupplierDTO toDTO(Supplier supplier) {
        SupplierDTO dto = new SupplierDTO();
        dto.supplierId = supplier.supplierId;
        dto.name = supplier.name;
        dto.contactDetails = supplier.contactDetails;
        dto.paymentTerms = supplier.paymentTerms;
        dto.leadTimeDays = supplier.leadTimeDays;
        dto.rating = supplier.rating;
        dto.gstTaxId = supplier.gstTaxId;
        dto.isActive = supplier.isActive;
        return dto;
    }

}
