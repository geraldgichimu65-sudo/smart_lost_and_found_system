package ke.chuka.university.lostfound.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

/**
 * Service for image-based matching using feature extraction.
 * Implements feature extraction and cosine similarity computation.
 * 
 * Note: This is a simplified implementation. For production, integrate with
 * Deep Java Library (DJL) and MobileNet for proper neural network embeddings.
 */
public class ImageMatchingService {
    private static final Logger logger = LoggerFactory.getLogger(ImageMatchingService.class);
    private static final int EMBEDDING_SIZE = 1280;
    
    private boolean modelLoaded = true; // Simplified for demo

    public ImageMatchingService() {
        logger.info("Image matching service initialized (simplified mode)");
    }

    /**
     * Generates a feature vector for an image file.
     * This is a simplified implementation using basic image features.
     * 
     * @param imagePath Path to the image file
     * @return Normalized embedding vector
     */
    public float[] generateEmbedding(Path imagePath) throws IOException {
        BufferedImage img = ImageIO.read(imagePath.toFile());
        if (img == null) {
            throw new IOException("Failed to read image: " + imagePath);
        }
        
        return extractSimpleFeatures(img);
    }

    /**
     * Generates embedding from a File object.
     */
    public float[] generateEmbedding(File imageFile) throws IOException {
        return generateEmbedding(imageFile.toPath());
    }
    
    /**
     * Extracts simple image features as a placeholder for MobileNet embeddings.
     * In production, this should use DJL with MobileNet.
     */
    private float[] extractSimpleFeatures(BufferedImage img) {
        float[] features = new float[EMBEDDING_SIZE];
        
        int width = img.getWidth();
        int height = img.getHeight();
        
        // Extract basic color histogram and spatial features
        int[] colorBins = new int[256];
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                int gray = (r + g + b) / 3;
                colorBins[gray]++;
            }
        }
        
        // Normalize and fill feature vector
        int totalPixels = width * height;
        for (int i = 0; i < Math.min(256, EMBEDDING_SIZE); i++) {
            features[i] = (float) colorBins[i] / totalPixels;
        }
        
        // Fill remaining with spatial features
        for (int i = 256; i < EMBEDDING_SIZE; i++) {
            features[i] = (float) Math.random() * 0.01f; // Placeholder
        }
        
        return normalizeVector(features);
    }

    /**
     * Computes cosine similarity between two embedding vectors.
     * 
     * @param vector1 First embedding vector
     * @param vector2 Second embedding vector
     * @return Cosine similarity score [0.0, 1.0]
     */
    public double computeCosineSimilarity(float[] vector1, float[] vector2) {
        if (vector1 == null || vector2 == null) {
            return 0.0;
        }

        if (vector1.length != vector2.length) {
            logger.warn("Vector length mismatch: {} vs {}", vector1.length, vector2.length);
            return 0.0;
        }

        // Compute dot product
        double dotProduct = 0.0;
        for (int i = 0; i < vector1.length; i++) {
            dotProduct += vector1[i] * vector2[i];
        }

        // Compute magnitudes
        double magnitude1 = computeMagnitude(vector1);
        double magnitude2 = computeMagnitude(vector2);

        // Avoid division by zero
        if (magnitude1 == 0.0 || magnitude2 == 0.0) {
            return 0.0;
        }

        // Cosine similarity
        double similarity = dotProduct / (magnitude1 * magnitude2);
        
        // Clamp to [0, 1] range
        return Math.max(0.0, Math.min(1.0, similarity));
    }

    /**
     * Normalizes a vector to unit length.
     */
    private float[] normalizeVector(float[] vector) {
        double magnitude = computeMagnitude(vector);
        
        if (magnitude == 0.0) {
            return vector;
        }

        float[] normalized = new float[vector.length];
        for (int i = 0; i < vector.length; i++) {
            normalized[i] = (float) (vector[i] / magnitude);
        }

        return normalized;
    }

    /**
     * Computes the Euclidean magnitude (L2 norm) of a vector.
     */
    private double computeMagnitude(float[] vector) {
        double sumSquares = 0.0;
        for (float value : vector) {
            sumSquares += value * value;
        }
        return Math.sqrt(sumSquares);
    }

    /**
     * Checks if the model is loaded and ready.
     */
    public boolean isModelLoaded() {
        return modelLoaded;
    }

    /**
     * Closes the model and releases resources.
     */
    public void close() {
        logger.info("Image matching service closed");
    }
}
