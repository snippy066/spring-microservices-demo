-- Creates a separate database + owner for each service that needs one.
CREATE USER product WITH PASSWORD 'product';
CREATE DATABASE productdb OWNER product;

CREATE USER "order" WITH PASSWORD 'order';
CREATE DATABASE orderdb OWNER "order";
