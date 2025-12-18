package org.rukh.purchaseorder.util;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@ApplicationScoped
public class SequenceGenerator {

     @Inject
    EntityManager entityManager;
    
    /**
     * Generates PO number in format: PO-YYYY-NNNNNN
     * Example: PO-2025-000001, PO-2025-000002
     */
    @Transactional
    public String generatePONumber() {
        String year = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy"));
        Long nextVal = getNextSequenceValue("po_number_seq");
        return String.format("PO-%s-%06d", year, nextVal);
    }
    
    /**
     * Generates PO number with year reset: PO-YYYY-NNNNNN
     * Sequence resets every year starting from 1
     * Example: PO-2025-000001, PO-2025-000002 ... PO-2026-000001
     */
    @Transactional
    public String generatePONumberWithYearReset() {
        String year = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy"));
        String sequenceName = "po_number_seq_" + year;
        
        // Create sequence for new year if doesn't exist
        createSequenceIfNotExists(sequenceName);
        
        Long nextVal = getNextSequenceValue(sequenceName);
        return String.format("PO-%s-%06d", year, nextVal);
    }
    
    /**
     * Generates GRN number in format: GRN-YYYY-NNNNNN
     */
    @Transactional
    public String generateGRNNumber() {
        String year = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy"));
        Long nextVal = getNextSequenceValue("grn_number_seq");
        return String.format("GRN-%s-%06d", year, nextVal);
    }
    
    /**
     * Generates GRN number with year reset
     */
    @Transactional
    public String generateGRNNumberWithYearReset() {
        String year = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy"));
        String sequenceName = "grn_number_seq_" + year;
        
        createSequenceIfNotExists(sequenceName);
        
        Long nextVal = getNextSequenceValue(sequenceName);
        return String.format("GRN-%s-%06d", year, nextVal);
    }
    
    /**
     * Generic method to get next value from a sequence
     */
    private Long getNextSequenceValue(String sequenceName) {
        Query query = entityManager.createNativeQuery(
            "SELECT nextval(:sequenceName)"
        );
        query.setParameter("sequenceName", sequenceName);
        return ((Number) query.getSingleResult()).longValue();
    }
    
    /**
     * Creates a sequence if it doesn't exist
     */
    private void createSequenceIfNotExists(String sequenceName) {
        try {
            Query checkQuery = entityManager.createNativeQuery(
                "SELECT EXISTS (SELECT 1 FROM pg_sequences WHERE sequencename = :seqName)"
            );
            checkQuery.setParameter("seqName", sequenceName);
            Boolean exists = (Boolean) checkQuery.getSingleResult();
            
            if (!exists) {
                Query createQuery = entityManager.createNativeQuery(
                    "CREATE SEQUENCE " + sequenceName + " START 1 INCREMENT 1"
                );
                createQuery.executeUpdate();
            }
        } catch (Exception e) {
            // Sequence might already exist due to race condition
            // Safe to ignore in most cases
        }
    }
    
    /**
     * Get current value of sequence without incrementing
     */
    public Long getCurrentSequenceValue(String sequenceName) {
        try {
            Query query = entityManager.createNativeQuery(
                "SELECT last_value FROM " + sequenceName
            );
            return ((Number) query.getSingleResult()).longValue();
        } catch (Exception e) {
            return 0L;
        }
    }

}
