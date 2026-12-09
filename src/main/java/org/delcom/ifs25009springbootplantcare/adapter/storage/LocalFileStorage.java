package org.delcom.ifs25009springbootplantcare.adapter.storage;

import org.delcom.ifs25009springbootplantcare.domain.entity.*;
import org.delcom.ifs25009springbootplantcare.domain.exception.*;
import org.delcom.ifs25009springbootplantcare.domain.port.*;
import org.delcom.ifs25009springbootplantcare.domain.repository.*;
import java.util.*;
import java.io.*;
import java.nio.file.*;
public class LocalFileStorage implements IFileStorage {
    private final Path root;
    public LocalFileStorage(Path root) { this.root = root; }

    public String store(String originalName, byte[] content) {
        String lower = originalName.toLowerCase(Locale.ROOT);
        String extension = lower.substring(lower.lastIndexOf('.') + 1);
        if (!Set.of("jpg", "jpeg", "png", "webp").contains(extension)) {
            throw new ValidationException("Format gambar harus jpg, png, atau webp");
        }
        String name = UUID.randomUUID() + "." + extension;
        try {
            Files.createDirectories(root);
            Files.write(root.resolve(name), content);
        } catch (IOException e) {
            throw new DomainException("Gagal menyimpan file");
        }
        return "/uploads/" + name;
    }

    public void delete(String path) {
        try {
            Files.deleteIfExists(root.resolve(path.substring(path.lastIndexOf('/') + 1)));
        } catch (IOException e) {
            throw new DomainException("Gagal menghapus file");
        }
    }
}
