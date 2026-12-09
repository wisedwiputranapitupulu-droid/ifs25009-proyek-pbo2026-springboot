package org.delcom.ifs25009springbootplantcare.domain.port;

public interface IFileStorage {
    String store(String originalName, byte[] content);
    void delete(String path);
}
