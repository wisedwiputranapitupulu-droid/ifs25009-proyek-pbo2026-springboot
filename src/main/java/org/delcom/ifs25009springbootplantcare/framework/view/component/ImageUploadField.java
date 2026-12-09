package org.delcom.ifs25009springbootplantcare.framework.view.component;

import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.server.streams.UploadHandler;
import com.vaadin.flow.server.StreamResource;
import org.delcom.ifs25009springbootplantcare.domain.port.IFileStorage;

import java.io.ByteArrayInputStream;
import java.util.Locale;

/** Upload gambar (JPG/PNG/WebP, maks 5MB) dengan preview 120x120. File baru disimpan lewat IFileStorage saat tombol Simpan. */
public class ImageUploadField extends VerticalLayout {
    public static final long MAX_BYTES = 5L * 1024 * 1024;
    private volatile byte[] data;
    private volatile String fileName;
    private final Image preview = new Image();

    public ImageUploadField(String label, String currentPath) {
        setPadding(false);
        setSpacing(false);
        Upload upload = new Upload(UploadHandler.inMemory((meta, bytes) -> {
            String error = validate(meta.fileName(), bytes);
            getUI().ifPresent(ui -> ui.access(() -> {
                if (error != null) {
                    Notification.show(error);
                    return;
                }
                data = bytes;
                fileName = meta.fileName();
                preview.setSrc(new StreamResource(fileName, () -> new ByteArrayInputStream(bytes)));
                preview.setVisible(true);
            }));
        }));
        upload.setAcceptedFileTypes("image/jpeg", "image/png", "image/webp", ".jpg", ".jpeg", ".png", ".webp");
        upload.setMaxFileSize((int) MAX_BYTES);
        upload.setMaxFiles(1);
        upload.setDropLabel(new com.vaadin.flow.component.html.Span(label + " (JPG/PNG/WebP, maks 5MB)"));
        upload.addFileRejectedListener(e -> Notification.show(e.getErrorMessage()));
        preview.addClassName("upload-preview");
        preview.setAlt("Preview");
        if (currentPath != null && !currentPath.isBlank()) preview.setSrc(currentPath);
        else preview.setVisible(false);
        add(upload, preview);
    }

    public static String validate(String name, byte[] b) {
        if (name == null || b == null || b.length == 0) return "File kosong";
        if (b.length > MAX_BYTES) return "Ukuran file maksimal 5MB";
        String n = name.toLowerCase(Locale.ROOT);
        boolean extOk = n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png") || n.endsWith(".webp");
        if (!extOk || !isImage(b)) return "File harus berupa gambar JPG, PNG, atau WebP";
        return null;
    }

    static boolean isImage(byte[] b) {
        boolean jpg = b.length > 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF;
        boolean png = b.length > 4 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G';
        boolean webp = b.length > 12 && b[0] == 'R' && b[1] == 'I' && b[2] == 'F' && b[3] == 'F'
                && b[8] == 'W' && b[9] == 'E' && b[10] == 'B' && b[11] == 'P';
        return jpg || png || webp;
    }

    public boolean hasNewFile() { return data != null; }

    /** Simpan file baru (jika ada) ke storage; kembalikan path baru, atau fallback bila tidak ada upload baru. */
    public String storeOrFallback(IFileStorage storage, String fallback) {
        return data == null ? fallback : storage.store(fileName, data);
    }
}
