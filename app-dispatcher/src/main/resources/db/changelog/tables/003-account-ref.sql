--liquibase formatted sql

--changeset  DmitriyFedotov:3-create-app-dispatcher-ref-info
CREATE TABLE ACC_APP_DISPATCHER.ACCOUNT_REF_DATABASE_INFO (
    ID        UUID PRIMARY KEY,
    ACCOUNT   VARCHAR(256) NOT NULL,
    JDBC_URL  VARCHAR(512),
    JDBC_TYPE VARCHAR(50),
    STATUS    VARCHAR(50) NOT NULL,
    INS_TS    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UPD_TS    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

--changeset  DmitriyFedotov:3-create-index-dispatcher-account-status
CREATE INDEX idx_acc_status
  ON ACC_APP_DISPATCHER.ACCOUNT_REF_DATABASE_INFO (ACCOUNT, STATUS);