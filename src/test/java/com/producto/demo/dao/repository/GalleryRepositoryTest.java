package com.producto.demo.dao.repository;

import com.producto.demo.service.storage.FileStorageService;
import java.nio.file.*;
import java.io.ByteArrayOutputStream;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class GalleryRepositoryTest {
    @TempDir Path temp;

    @Test void storesOnlyDecodedPixels() throws Exception {
        var service = new FileStorageService(temp.toString());
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(4, 3, BufferedImage.TYPE_INT_RGB), "jpeg", bytes);
        var input = new MockMultipartFile("file", "foto.jpg", "image/jpeg", bytes.toByteArray());
        var url = service.save(2L, input);
        assertTrue(url.matches("/uploads/2-[a-f0-9-]+[.]png"));
        var image = service.read(url.substring("/uploads/".length()));
        assertEquals('P', image[1]);
        service.remove(url);
        try (var contents = Files.list(temp)) { assertEquals(0, contents.count()); }
    }

    @Test void rejectsUnreadableFiles() {
        var service = new FileStorageService(temp.toString());
        var data = new MockMultipartFile("file", "foto.png", "image/png", new byte[]{1, 2, 3});
        assertThrows(ResponseStatusException.class, () -> service.save(1L, data));
        assertThrows(ResponseStatusException.class, () -> service.read("otro.txt"));
    }
}
