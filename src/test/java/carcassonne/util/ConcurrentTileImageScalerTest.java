package carcassonne.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.awt.image.MultiResolutionImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import javax.swing.ImageIcon;
import javax.swing.JLabel;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import carcassonne.model.tile.Tile;
import carcassonne.model.tile.TileRotation;
import carcassonne.model.tile.TileType;
import carcassonne.settings.GameSettings;
import carcassonne.view.util.ZoomConfig;

/**
 * JUnit 5 test for {@link ConcurrentTileImageScaler}. Tests thread-safety and correctness of concurrent image scaling
 * operations.
 */
class ConcurrentTileImageScalerTest {

    private static final int MIN_SIZE = ZoomConfig.MIN_LEVEL.pixels();
    private static final int MAX_SIZE = ZoomConfig.MAX_LEVEL.pixels();
    private static final int STEP_SIZE = ZoomConfig.STEP_SMALL.pixels();

    private static final int THREAD_COUNT = 200;
    private static final int OPERATIONS_PER_THREAD = 300;
    public static final int TARGET_SIZE = 128;
    private static final double SCREEN_SCALING = 1.25;
    private static final int PAINTED_SIZE = (int) (TARGET_SIZE * SCREEN_SCALING);
    private static final int PREVIEW_SIZE = GameSettings.TILE_RESOLUTION / 2; // smallest halved size that fits both sizes above!
    private static final Random RANDOM = new Random(1337);

    private List<Tile> validTiles;

    @BeforeAll
    static void requireHeadfulAwt() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Requires headful AWT to run.");
    }

    @BeforeEach
    void setUp() {
        TileImageScalingCache.clear();
        validTiles = TileType.validTiles().stream().map(Tile::new).toList();
        assertFalse(validTiles.isEmpty(), "Valid tiles list should not be empty!");
    }

    @ParameterizedTest(name = "fast scaling = {0}")
    @ValueSource(booleans = {true, false})
    void testGetScaledImage_BasicFunctionality(boolean fastScaling) {
        Tile tile = validTiles.getFirst();
        Image image = ConcurrentTileImageScaler.getScaledImage(tile, TARGET_SIZE, fastScaling);
        checkImageProperties(image);
    }

    @ParameterizedTest(name = "fast scaling = {0}")
    @ValueSource(booleans = {true, false})
    void testGetScaledMultiResolutionImage_BasicFunctionality(boolean fastScaling) {
        Tile tile = validTiles.getFirst();
        Image image = ConcurrentTileImageScaler.getScaledMultiResolutionImage(tile, TARGET_SIZE, fastScaling);
        checkImageProperties(image);
        Image variant = ((MultiResolutionImage) image).getResolutionVariant(TARGET_SIZE, TARGET_SIZE);
        assertEquals(fastScaling ? PREVIEW_SIZE : TARGET_SIZE, variant.getWidth(null), "Only previews should be larger than required!");
    }

    @ParameterizedTest(name = "required size = {0}, preview size = {1}")
    @CsvSource({"251, 500", "250, 250", "62, 62", "16, 31"})
    void testGetScaledMultiResolutionImage_PreviewSizes(int requiredSize, int previewSize) {
        Image image = ConcurrentTileImageScaler.getScaledMultiResolutionImage(validTiles.getFirst(), requiredSize, true);
        Image variant = ((MultiResolutionImage) image).getResolutionVariant(requiredSize, requiredSize);
        assertEquals(previewSize, variant.getWidth(null), "Preview should have the smallest halved size that is large enough!");
    }

    @Test
    void testGetScaledMultiResolutionImage_NeverExceedsOriginalResolution() {
        Image image = ConcurrentTileImageScaler.getScaledMultiResolutionImage(validTiles.getFirst(), MAX_SIZE, false);
        Image variant = ((MultiResolutionImage) image).getResolutionVariant(2 * MAX_SIZE, 2 * MAX_SIZE);
        assertEquals(GameSettings.TILE_RESOLUTION, variant.getWidth(null), "Image should not be larger than the original!");
    }

    @ParameterizedTest(name = "fast scaling = {0}")
    @ValueSource(booleans = {true, false})
    void testGetScaledMultiResolutionImage_ScalesOnlyWhenPainted(boolean fastScaling) {
        Tile tile = validTiles.getFirst();
        ImageIcon icon = new ImageIcon(ConcurrentTileImageScaler.getScaledMultiResolutionImage(tile, TARGET_SIZE, fastScaling));
        assertNull(TileImageScalingCache.getOriginal(tile), "Tile should not be loaded before it is painted!");

        BufferedImage screen = new BufferedImage(PAINTED_SIZE, PAINTED_SIZE, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = screen.createGraphics();
        graphics.scale(SCREEN_SCALING, SCREEN_SCALING);
        icon.paintIcon(new JLabel(), graphics, 0, 0); // without a component, unfinished images are painted as well!
        graphics.dispose();

        assertNotNull(TileImageScalingCache.getCached(tile, fastScaling ? PREVIEW_SIZE : PAINTED_SIZE), "Painted image should be cached!");
        assertNull(TileImageScalingCache.getCached(tile, TARGET_SIZE), "Size without screen scaling should not be created!");
        assertNotEquals(Color.BLACK.getRGB(), screen.getRGB(TARGET_SIZE, TARGET_SIZE), "Tile should be painted immediately!");
    }

    @ParameterizedTest(name = "fast scaling = {0}")
    @ValueSource(booleans = {true, false})
    void testGetScaledImage_Caching(boolean fastScaling) {
        Tile tile = validTiles.getFirst();

        Image image1 = ConcurrentTileImageScaler.getScaledImage(tile, TARGET_SIZE, fastScaling);
        Image image2 = ConcurrentTileImageScaler.getScaledImage(tile, TARGET_SIZE, fastScaling);

        checkImageProperties(image1);
        checkImageProperties(image2);
        assertSame(image1, image2, "Cached images should be the same instance!");
    }

    @Test
    void testGetScaledImage_SmoothImageReplacesPreview() {
        Tile tile = validTiles.getFirst();

        Image preview = ConcurrentTileImageScaler.getScaledImage(tile, TARGET_SIZE, true);
        Image smoothImage = ConcurrentTileImageScaler.getScaledImage(tile, TARGET_SIZE, false);

        assertNotSame(preview, smoothImage, "Preview should not be returned for smooth scaling!");
        assertSame(smoothImage, TileImageScalingCache.getCached(tile, TARGET_SIZE).image(), "Smooth image should replace the preview!");
    }

    @ParameterizedTest(name = "fast scaling = {0}")
    @ValueSource(booleans = {true, false})
    void testGetScaledImage_OriginalResolutionReturnsOriginal(boolean fastScaling) {
        Tile tile = validTiles.getFirst();

        Image image1 = ConcurrentTileImageScaler.getScaledImage(tile, GameSettings.TILE_RESOLUTION, fastScaling);
        Image image2 = ConcurrentTileImageScaler.getScaledImage(tile, GameSettings.TILE_RESOLUTION, !fastScaling);
        CachedImage original = TileImageScalingCache.getOriginal(tile);

        assertSame(image1, image2, "Original image should be returned regardless of the scaling mode!");
        assertNotNull(original, "Original image should be cached!");
        assertSame(image1, original.image(), "Original image should not be replaced by a scaled copy!");
        assertInstanceOf(BufferedImage.class, image1, "Original image should be the decoded image, not a lazy scaled copy!");
    }

    private static void checkImageProperties(Image image) {
        assertNotNull(image, "Scaled image should not be null");
        assertEquals(TARGET_SIZE, image.getWidth(null), "Image width should match target size!");
        assertEquals(TARGET_SIZE, image.getHeight(null), "Image height should match target size!");
    }

    @ParameterizedTest(name = "fast scaling = {0}")
    @ValueSource(booleans = {true, false})
    void testConcurrentScaling(boolean fastScaling) throws InterruptedException {
        try (ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT)) {
            CountDownLatch latch = new CountDownLatch(THREAD_COUNT);
            AtomicInteger exceptionCount = new AtomicInteger(0);
            List<Tile> tiles = createTestTiles();

            for (int i = 0; i < THREAD_COUNT; i++) {
                executor.submit(() -> {
                    try {
                        for (int j = 0; j < OPERATIONS_PER_THREAD; j++) {
                            Tile tile;
                            int targetSize;
                            synchronized (RANDOM) {
                                tile = tiles.get(RANDOM.nextInt(tiles.size()));
                                targetSize = MIN_SIZE + STEP_SIZE * RANDOM.nextInt((MAX_SIZE - MIN_SIZE) / STEP_SIZE + 1);
                            }

                            Image image = ConcurrentTileImageScaler.getScaledImage(tile, targetSize, fastScaling);
                            assertNotNull(image, "Scaled image should not be null");
                        }
                    } catch (Throwable e) {
                        exceptionCount.incrementAndGet();
                        e.printStackTrace();
                    } finally {
                        latch.countDown();
                    }
                });
            }

            assertTrue(latch.await(30, TimeUnit.SECONDS), "Test should complete within timeout");
            executor.shutdown();
            assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor should terminate");

            assertEquals(0, exceptionCount.get(), "No exceptions should occur during concurrent scaling");
        }
    }

    private List<Tile> createTestTiles() {
        List<Tile> tiles = new ArrayList<>();
        for (TileType type : TileType.validTiles()) {
            for (TileRotation rotation : TileRotation.values()) {
                Tile tile = new Tile(type);
                tile.rotateTo(rotation);
                tiles.add(tile);
            }
        }
        return tiles;
    }
}