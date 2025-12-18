# Database Schema SQL (optional - for manual setup)
CREATE TABLE suppliers (
    supplier_id BIGSERIAL PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    contact_details VARCHAR(500),
    payment_terms VARCHAR(20) NOT NULL,
    lead_time_days INTEGER,
    rating DECIMAL(3,2),
    gst_tax_id VARCHAR(50),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE purchase_orders (
    po_id BIGSERIAL PRIMARY KEY,
    po_number VARCHAR(50) UNIQUE NOT NULL,
    supplier_id BIGINT NOT NULL REFERENCES suppliers(supplier_id),
    po_date DATE NOT NULL,
    expected_delivery_date DATE,
    status VARCHAR(20) NOT NULL,
    total_amount DECIMAL(15,2) DEFAULT 0,
    created_by VARCHAR(100),
    approved_by VARCHAR(100),
    approved_at TIMESTAMP,
    sent_at TIMESTAMP,
    sent_mode VARCHAR(50),
    notes VARCHAR(1000),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE purchase_order_items (
    po_item_id BIGSERIAL PRIMARY KEY,
    po_id BIGINT NOT NULL REFERENCES purchase_orders(po_id),
    sku VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    ordered_quantity DECIMAL(15,2) NOT NULL,
    unit_price DECIMAL(15,2) NOT NULL,
    tax DECIMAL(5,2) DEFAULT 0,
    line_total DECIMAL(15,2),
    received_quantity DECIMAL(15,2) DEFAULT 0,
    pending_quantity DECIMAL(15,2)
);

CREATE TABLE goods_receipt_notes (
    grn_id BIGSERIAL PRIMARY KEY,
    grn_number VARCHAR(50) UNIQUE NOT NULL,
    po_id BIGINT NOT NULL REFERENCES purchase_orders(po_id),
    received_date DATE NOT NULL,
    received_by VARCHAR(100),
    quality_check_status VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE grn_items (
    grn_item_id BIGSERIAL PRIMARY KEY,
    grn_id BIGINT NOT NULL REFERENCES goods_receipt_notes(grn_id),
    po_item_id BIGINT NOT NULL REFERENCES purchase_order_items(po_item_id),
    received_quantity DECIMAL(15,2) NOT NULL,
    damaged_quantity DECIMAL(15,2) DEFAULT 0,
    rejected_quantity DECIMAL(15,2) DEFAULT 0,
    accepted_quantity DECIMAL(15,2),
    remarks VARCHAR(500)
);

CREATE TABLE invoices (
    invoice_id BIGSERIAL PRIMARY KEY,
    supplier_invoice_no VARCHAR(100) NOT NULL,
    po_id BIGINT NOT NULL REFERENCES purchase_orders(po_id),
    invoice_date DATE NOT NULL,
    invoice_amount DECIMAL(15,2) NOT NULL,
    payment_status VARCHAR(20) NOT NULL,
    payment_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes for better performance
CREATE INDEX idx_po_supplier ON purchase_orders(supplier_id);
CREATE INDEX idx_po_status ON purchase_orders(status);
CREATE INDEX idx_po_date ON purchase_orders(po_date);
CREATE INDEX idx_poi_po ON purchase_order_items(po_id);
CREATE INDEX idx_grn_po ON goods_receipt_notes(po_id);
CREATE INDEX idx_grni_grn ON grn_items(grn_id);
CREATE INDEX idx_inv_po ON invoices(po_id);

-- Add a sequence
CREATE SEQUENCE po_number_seq START 1;

-- Modify the column to use default value
ALTER TABLE purchase_orders 
ALTER COLUMN po_number SET DEFAULT 'PO-' || TO_CHAR(CURRENT_DATE, 'YYYY') || '-' || LPAD(nextval('po_number_seq')::text, 4, '0');