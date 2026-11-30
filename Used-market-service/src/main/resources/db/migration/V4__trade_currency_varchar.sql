-- V2 created trade.currency as char(3); align it with listing.currency and the Trade entity (varchar(3)).
ALTER TABLE trade ALTER COLUMN currency TYPE varchar(3);
