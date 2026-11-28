-- SOA Project Unified Database Initialization
-- All microservice tables (users, complaints, assignments, notifications) reside in this database.
-- This script is safe to run multiple times — it creates the database only if it does not already exist.

SELECT 'CREATE DATABASE soa_project'
WHERE NOT EXISTS (
    SELECT FROM pg_database WHERE datname = 'soa_project'
)\gexec
