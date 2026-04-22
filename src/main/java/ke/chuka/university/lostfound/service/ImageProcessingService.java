package ke.chuka.university.lostfound.service;

import com.drew.imaging.ImageMetadataReader;
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.ExifIFD0Directory;
import com.drew.metadata.exif.GpsDirectory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Handles image processing including EXIF metadata removal and validation.
 */
public class ImageProcessingService {
    private static final Logger logger = LoggerFactory.getLogger(ImageProcessingService.class);
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final String[] ALLOWED_EXTENSIONS = {".jpg", ".jpeg", ".png"};

    private final String imageStoragePath;
    private final SecurityService securityService;

    public ImageProcessingService(String imageStoragePath, SecurityService securityService) {
        this.imageStoragePath = imageStoragePath;
        this.securityService = securityService;
        ensureStorageDirectory();
    }

    private void ensureStorageDirectory() {
        try {
            Path path = Paths.get(imageStoragePath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                logger.info("Created image storage directory: {}", imageStoragePath);
            }
        } catch (IOException e) {
            logger.error("Failed to create image storage directory", e);
            throw new RuntimeException("Image storage initialization failed", e);
        }
    }

    /**
     * Validates an image file for size and format.
     */
    public boolean validateImage(File imageFile) {
        // Check file size
        if (imageFile.length() > MAX_FILE_SIZE) {
            logger.warn("Image file too large: {} bytes", imageFile.length());
            return false;
        }

        // Check extension
        String fileName = imageFile.getName().toLowerCase();
        boolean validExtension = false;
        for (String ext : ALLOWED_EXTENSIONS) {
            if (fileName.endsWith(ext)) {
                validExtension = true;
                break;
            }
        }

        if (!validExtension) {
            logger.warn("Invalid image extension: {}", fileName);
            return false;
        }

        // Try to read as image
        try {
            BufferedImage img = ImageIO.read(imageFile);
            if (img == null) {
                logger.warn("File is not a valid image: {}", fileName);
                return false;
            }
        } catch (IOException e) {
            logger.warn("Failed to read image file: {}", fileName, e);
            return false;
        }

        return true;
    }

    /**
     * Processes and stores an image file, stripping EXIF metadata.
     * 
     * @param sourceFile Original image file
     * @return Path to the stored processed image
     */
    public Path processAndStoreImage(File sourceFile) throws IOException {
        if (!validateImage(sourceFile)) {
            throw new IllegalArgumentException("Invalid image file");
        }

        // Generate secure filename
        String extension = getFileExtension(sourceFile.getName());
        String secureFileName = securityService.generateSecureFileName(extension);
        Path targetPath = Paths.get(imageStoragePath, secureFileName);

        // Read image (this strips EXIF automatically when re-saved)
        BufferedImage image = ImageIO.read(sourceFile);
        
        // Determine format
        String formatName = extension.substring(1).toUpperCase();
        if (formatName.equals("JPG")) {
            formatName = "JPEG";
        }

        // Write without metadata
        ImageIO.write(image, formatName, targetPath.toFile());

        logger.info("Image processed and stored: {}", secureFileName);
        return targetPath;
    }

    /**
     * Checks if an image file contains GPS metadata.
     */
    public boolean hasGpsMetadata(File imageFile) {
        try {
            Metadata metadata = ImageMetadataReader.readMetadata(imageFile);
            GpsDirectory gpsDirectory = metadata.getFirstDirectoryOfType(GpsDirectory.class);
            return gpsDirectory != null && !gpsDirectory.getTags().isEmpty();
        } catch (Exception e) {
            logger.debug("Could not read metadata from image", e);
            return false;
        }
    }

    /**
     * Gets the file extension from a filename.
     */
    private String getFileExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot > 0) {
            return fileName.substring(lastDot);
        }
        return "";
    }

    /**
     * Deletes an image file from storage.
     */
    public boolean deleteImage(String fileName) {
        try {
            Path imagePath = Paths.get(imageStoragePath, fileName);
            return Files.deleteIfExists(imagePath);
        } catch (IOException e) {
            logger.error("Failed to delete image: {}", fileName, e);
            return false;
        }
    }

    public String getImageStoragePath() {
        return imageStoragePath;
    }
}
