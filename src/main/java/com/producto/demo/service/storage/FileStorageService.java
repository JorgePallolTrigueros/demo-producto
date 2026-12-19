package com.producto.demo.service.storage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.io.*;
import java.nio.file.*;
import java.util.*;

@Slf4j
@RestController
public class FileStorageService {
    private static final String PREFIX = "/uploads/";
    private final Path root;

    public FileStorageService(@Value("${catalog.images}") String path) {
        root = Path.of(path).toAbsolutePath().normalize();
    }

    public String save(long id, MultipartFile file) {
        if (file == null || file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        if (file.getSize() > 4 * 1024 * 1024) throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE);
        var image = decode(file);
        String name = id + "-" + UUID.randomUUID() + ".png";
        boolean created = false;
        try {
            Files.createDirectories(root);
            try (var output = Files.newOutputStream(root.resolve(name), StandardOpenOption.CREATE_NEW)) {
                created = true;
                if (!ImageIO.write(image, "png", output)) throw new IOException("PNG");
            }
            return PREFIX + name;
        } catch (IOException ex) {
            if (created) remove(PREFIX + name);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private static java.awt.image.BufferedImage decode(MultipartFile file) {
        try (var in = file.getInputStream(); var data = new MemoryCacheImageInputStream(in)) {
            var readers = ImageIO.getImageReaders(data);
            if (!readers.hasNext()) throw invalid();
            var reader = readers.next();
            try {
                if (!Set.of("png","jpeg").contains(reader.getFormatName().toLowerCase(Locale.ROOT))) throw invalid();
                reader.setInput(data, true, true);
                int width = reader.getWidth(0), height = reader.getHeight(0);
                if (width > 4096 || height > 4096 || (long) width * height > 8_000_000) throw invalid();
                return reader.read(0);
            } finally {
                reader.dispose();
            }
        } catch (IOException | IllegalArgumentException ex) {
            throw invalid();
        }
    }

    private static ResponseStatusException invalid() {
        return new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }

    private static boolean valid(String name) {
        return name.matches("[0-9]+-[a-f0-9-]{36}[.]png");
    }

    @GetMapping(value = "/uploads/{name}", produces = MediaType.IMAGE_PNG_VALUE)
    public byte[] read(@PathVariable String name) {
        if (!valid(name)) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        try (var input = Files.newInputStream(root.resolve(name), LinkOption.NOFOLLOW_LINKS)) {
            return input.readAllBytes();
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    public void remove(String url) {
        if (url == null || !url.startsWith(PREFIX)) return;
        String name = url.substring(PREFIX.length());
        if (!valid(name)) return;
        try {
            Files.deleteIfExists(root.resolve(name));
        } catch (IOException ex) {
            log.warn("No se pudo retirar una imagen del catálogo");
        }
    }
}
