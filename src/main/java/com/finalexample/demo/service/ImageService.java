package com.finalexample.demo.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Iterator;
import java.util.UUID;

@Service
public class ImageService {

    @Value("${app.image.upload.path}")
    private String IMAGE_FOLDER_PATH;

    @Value("${app.image.upload.handler}")
    private String IMAGE_BASE_ENDPOINT;

    public boolean isValidImage(MultipartFile file) throws IOException {
        return file != null && !file.isEmpty() && findExtension(file) != null;
    }

    public String saveImage(MultipartFile file, Long carListingId) throws IOException {
        if (!isValidImage(file)) {
            throw new IOException("The file is not a JPG or PNG image.");
        }

        Path uploadPath = Paths.get(IMAGE_FOLDER_PATH, String.valueOf(carListingId));
        Files.createDirectories(uploadPath);

        // The name is generated, so the user's file name cannot change the path
        String fileName = UUID.randomUUID() + findExtension(file);

        try (InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, uploadPath.resolve(fileName));
        }

        return fileName;
    }

    public String getImagePath(long id, String imageName) {
        return String.format("/%s/%d/%s", IMAGE_BASE_ENDPOINT, id, imageName);
    }

    // Looks at the content of the file, not at its name
    private String findExtension(MultipartFile file) throws IOException {
        try (InputStream inputStream = file.getInputStream();
                ImageInputStream imageInputStream = ImageIO.createImageInputStream(inputStream)) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(imageInputStream);

            if (!readers.hasNext()) {
                return null;
            }

            String format = readers.next().getFormatName();

            if ("JPEG".equalsIgnoreCase(format)) {
                return ".jpg";
            }
            if ("png".equalsIgnoreCase(format)) {
                return ".png";
            }
            return null;
        }
    }
}