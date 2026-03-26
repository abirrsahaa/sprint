-- 02_recharge_schema.sql
-- Comprehensive schema initialization for all microservices.

-- Ensure we are in the correct Pluggable Database (PDB)
-- The gvenzl image usually uses XEPDB1 or XE.
DECLARE
  v_pdb_name VARCHAR2(30);
BEGIN
  -- Try to switch to XEPDB1 first
  BEGIN
    EXECUTE IMMEDIATE 'ALTER SESSION SET CONTAINER = XEPDB1';
  EXCEPTION
    WHEN OTHERS THEN
      -- If XEPDB1 fails, try XE
      BEGIN
        EXECUTE IMMEDIATE 'ALTER SESSION SET CONTAINER = XE';
      EXCEPTION
        WHEN OTHERS THEN
          NULL; -- Already in PDB or different PDB name
      END;
  END;
END;
/

-- Switch to the SCOTT user context
-- This user is created automatically by the Docker image using APP_USER environment variable.
ALTER SESSION SET CURRENT_SCHEMA = SCOTT;

-- ==========================================================
-- 1. Create Sequences
-- ==========================================================
DECLARE
  PROCEDURE create_seq_if_not_exists(p_seq_name IN VARCHAR2) IS
    v_count NUMBER;
  BEGIN
    SELECT count(*) INTO v_count FROM user_sequences WHERE sequence_name = UPPER(p_seq_name);
    IF v_count = 0 THEN
      EXECUTE IMMEDIATE 'CREATE SEQUENCE ' || p_seq_name || ' START WITH 1 INCREMENT BY 1 NOCACHE';
      DBMS_OUTPUT.PUT_LINE('Sequence ' || p_seq_name || ' created.');
    ELSE
      DBMS_OUTPUT.PUT_LINE('Sequence ' || p_seq_name || ' already exists.');
    END IF;
  END;
BEGIN
  create_seq_if_not_exists('recharge_seq');
  create_seq_if_not_exists('user_seq');
  create_seq_if_not_exists('operator_seq');
  create_seq_if_not_exists('plan_seq');
  create_seq_if_not_exists('transaction_seq');
  create_seq_if_not_exists('notification_seq');
END;
/

-- ==========================================================
-- 2. Create Missing Tables (Specifically RECHARGE_RECORDS)
-- ==========================================================
DECLARE
  v_count NUMBER;
BEGIN
  SELECT count(*) INTO v_count FROM user_tables WHERE table_name = 'RECHARGE_RECORDS';
  IF v_count = 0 THEN
    EXECUTE IMMEDIATE 'CREATE TABLE RECHARGE_RECORDS (
        id NUMBER PRIMARY KEY,
        user_id NUMBER NOT NULL,
        operator_id NUMBER NOT NULL,
        plan_id NUMBER NOT NULL,
        mobile_number VARCHAR2(255) NOT NULL,
        amount NUMBER(10, 2) NOT NULL,
        status VARCHAR2(255) NOT NULL,
        created_at TIMESTAMP NOT NULL,
        updated_at TIMESTAMP
    )';
    DBMS_OUTPUT.PUT_LINE('Table RECHARGE_RECORDS created.');
  ELSE
    DBMS_OUTPUT.PUT_LINE('Table RECHARGE_RECORDS already exists.');
  END IF;
END;
/
