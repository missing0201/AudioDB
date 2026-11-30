package com.pm.mediaservice.service;

public interface StorageService {
    void store(String key, byte[] data);
    byte[] load(String key);
    void delete(String key);
}