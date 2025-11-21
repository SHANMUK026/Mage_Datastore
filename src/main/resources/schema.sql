-- Database Schema for Mage Datastores (PostgreSQL)
-- Note: This file is for reference only
-- With spring.jpa.hibernate.ddl-auto=update, Hibernate manages schema automatically
-- DROP statements are commented out to prevent data loss

-- Schema: mage
CREATE SCHEMA IF NOT EXISTS mage;

-- Table 1: engine_lookup_values
-- DROP TABLE IF EXISTS mage.engine_lookup_values;  -- Commented out to preserve data

CREATE TABLE IF NOT EXISTS mage.engine_lookup_values (
    elv_id BIGSERIAL PRIMARY KEY,
    lookup_type VARCHAR(50) NOT NULL,
    lookup_code VARCHAR(255) NOT NULL,
    meaning VARCHAR(255) NOT NULL,
    description VARCHAR(255) NOT NULL,
    created_by_user_id INTEGER,
    created_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_updated_by_user_id INTEGER,
    last_updated_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_elv_lookup_code UNIQUE (lookup_code)
);

-- Table 2: new_inst_param_types
-- DROP TABLE IF EXISTS mage.new_inst_param_types;  -- Commented out to preserve data

CREATE TABLE IF NOT EXISTS mage.new_inst_param_types (
    product_id INTEGER NOT NULL,
    param_code VARCHAR(255) NOT NULL,
    mv_db_name VARCHAR(255),
    instance_type VARCHAR(255) NOT NULL,
    param_name VARCHAR(255) NOT NULL,
    param_desc VARCHAR(255) NOT NULL,
    default_value VARCHAR(255) NOT NULL,
    enabled_flag CHAR(1) NOT NULL,
    PRIMARY KEY (product_id, param_code, mv_db_name)
);

