package carcassonne.model.grid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import carcassonne.model.ai.TemporaryTile;
import carcassonne.model.terrain.TerrainType;
import carcassonne.model.tile.Tile;
import carcassonne.model.tile.TileRotation;
import carcassonne.model.tile.TileType;

/**
 * Test cases for building {@link GridPattern}s directly on a {@link Grid}. The foundation tile is a
 * {@link TileType#CastleWallRoad} with a castle to the north and a road from west to east.
 */
class GridPatternTest {

    private static final boolean ALLOW_ENCLAVES = true;

    @Test
    @DisplayName("A castle closed by two tiles around the foundation castle is complete.")
    void testCastleAcrossThreeTiles() {
        Grid grid = new Grid(3, 3, ALLOW_ENCLAVES);
        place(grid, TileType.CastleEdge, TileRotation.TILTED_RIGHT, 1, 0); // castle to the south and east
        place(grid, TileType.CastleWall, TileRotation.TILTED_LEFT, 2, 0); // castle to the west

        CastleAndRoadPattern castle = new CastleAndRoadPattern(grid.getFoundation(), GridDirection.NORTH, TerrainType.CASTLE);

        assertEquals(3, castle.getSize(), "Castle should contain the foundation and both placed tiles!");
        assertTrue(castle.isComplete(), "Castle should be closed on all sides!");
        assertEquals(6, castle.getPatternScore(), "Castle should score 2 points per tile for 3 tiles without emblem!");
    }

    @Test
    @DisplayName("A castle that reaches a tile from two sides counts each tile once.")
    void testCastleLoopCountsEachTileOnce() {
        Grid grid = new Grid(3, 5, ALLOW_ENCLAVES);
        place(grid, TileType.CastleCenterSide, TileRotation.TILTED_RIGHT, 1, 1); // castle to the north, east and south
        place(grid, TileType.CastleEdge, TileRotation.TILTED_LEFT, 2, 1); // castle to the north and west
        place(grid, TileType.CastleEdge, TileRotation.TILTED_RIGHT, 1, 0); // castle to the east and south
        place(grid, TileType.CastleEdge, TileRotation.UPSIDE_DOWN, 2, 0); // castle to the south and west

        CastleAndRoadPattern castle = new CastleAndRoadPattern(grid.getFoundation(), GridDirection.NORTH, TerrainType.CASTLE);

        assertEquals(5, castle.getSize(), "Castle should count the foundation and the 4 ring tiles once each!");
        assertTrue(castle.isComplete(), "Castle should be closed on all sides!");
        assertEquals(12, castle.getPatternScore(), "Castle should score 5 tiles * 2 + 2 for the emblem on the castle center side tile!");
    }

    @Test
    @DisplayName("A road splits the fields of a tile, and only the north field is next to the castle.")
    void testRoadSplitsFields() {
        Grid grid = new Grid(1, 3, ALLOW_ENCLAVES);
        place(grid, TileType.CastleWall, TileRotation.UPSIDE_DOWN, 0, 0); // closes the castle of the foundation
        GridSpot foundation = grid.getFoundation();

        FieldsPattern northFields = new FieldsPattern(foundation, GridDirection.NORTH_WEST);

        assertTrue(foundation.isUntagged(GridDirection.SOUTH_WEST), "Fields south of the road should not be part of the north fields!");
        FieldsPattern southFields = new FieldsPattern(foundation, GridDirection.SOUTH_WEST);
        assertEquals(1, northFields.getSize(), "North fields should only contain the foundation!");
        assertEquals(1, southFields.getSize(), "South fields should only contain the foundation!");
        assertEquals(3, northFields.getPatternScore(), "North fields should score 3 for the completed castle!");
        assertEquals(0, southFields.getPatternScore(), "South fields should not score because they touch no castle!");
    }

    @Test
    @DisplayName("A field next to two completed castles scores each castle once.")
    void testFieldNextToTwoCastles() {
        Grid grid = new Grid(3, 3, ALLOW_ENCLAVES);
        place(grid, TileType.CastleWall, TileRotation.UPSIDE_DOWN, 1, 0); // closes the castle of the foundation
        place(grid, TileType.CastleWallEntryLeft, TileRotation.UP, 2, 1); // castle to the north, road to the west
        place(grid, TileType.CastleWall, TileRotation.UPSIDE_DOWN, 2, 0); // closes the castle on top of the tile below

        // Each castle touches the field on several positions of its tile, but still counts once: 2 castles * 3 points.
        FieldsPattern fields = new FieldsPattern(grid.getSpot(1, 0), GridDirection.NORTH);

        assertEquals(2, fields.getSize(), "Fields should contain the two tiles on top of the castles!");
        assertEquals(6, fields.getPatternScore(), "Fields should score 3 for each of the two castles!");
    }

    @Test
    @DisplayName("A cathedral tile has a monastery pattern and a castle pattern that are separate.")
    void testCathedralPatterns() {
        Grid grid = new Grid(1, 3, ALLOW_ENCLAVES);
        place(grid, TileType.MonasteryCastle, TileRotation.UP, 0, 0);
        GridSpot cathedral = grid.getSpot(0, 0);

        MonasteryPattern monastery = new MonasteryPattern(cathedral);
        CastleAndRoadPattern castle = new CastleAndRoadPattern(cathedral, GridDirection.NORTH, TerrainType.CASTLE);

        assertFalse(monastery.isComplete(), "Monastery should be incomplete without its 8 neighbors!");
        assertEquals(2, monastery.getSize(), "Monastery should contain itself and the foundation as only neighbor!");
        assertEquals(2, monastery.getPatternScore(), "Monastery should score 1 point per tile of the pattern!");
        assertFalse(castle.isComplete(), "Castle should be open to the grid border!");
        assertEquals(2, castle.getSize(), "Castle should contain the cathedral tile and the foundation!");
        assertEquals(3, castle.getPatternScore(), "Castle should score (2 tiles * 2 + 2 for the emblem) / 2 because it is unfinished!");
    }

    @Test
    @DisplayName("A field remembers a completed castle on its spots, and later fields reuse it.")
    void testCompleteCastleIsRemembered() {
        Grid grid = new Grid(1, 3, ALLOW_ENCLAVES);
        place(grid, TileType.CastleWall, TileRotation.UPSIDE_DOWN, 0, 0); // closes the castle of the foundation
        GridSpot foundation = grid.getFoundation();

        FieldsPattern firstFields = new FieldsPattern(foundation, GridDirection.NORTH_WEST);
        CastleAndRoadPattern castle = foundation.getCompleteCastle(GridDirection.NORTH);
        FieldsPattern secondFields = new FieldsPattern(grid.getSpot(0, 0), GridDirection.NORTH);

        assertNotNull(castle, "Completed castle should be remembered on the foundation!");
        assertSame(castle, grid.getSpot(0, 0).getCompleteCastle(GridDirection.SOUTH), "Both tiles should remember the same castle!");
        assertEquals(firstFields.getPatternScore(), secondFields.getPatternScore(), "Fields should score the remembered castle like a new one!");
    }

    @Test
    @DisplayName("Removing a tile forgets the complete castle it belongs to on all of its spots.")
    void testRemovedTileForgetsCompleteCastle() {
        Grid grid = new Grid(1, 3, ALLOW_ENCLAVES);
        Tile temporaryTile = new TemporaryTile(new Tile(TileType.CastleWall), TileRotation.UPSIDE_DOWN);
        assertTrue(grid.place(0, 0, temporaryTile), "Temporary tile should close the castle of the foundation!");
        new FieldsPattern(grid.getFoundation(), GridDirection.NORTH_WEST);
        assertNotNull(grid.getFoundation().getCompleteCastle(GridDirection.NORTH), "Completed castle should be remembered on the foundation!");

        grid.getSpot(0, 0).removeTile();

        assertNull(grid.getFoundation().getCompleteCastle(GridDirection.NORTH), "Castle should be forgotten once one of its tiles is removed!");
        assertNull(grid.getSpot(0, 0).getCompleteCastle(GridDirection.SOUTH), "Castle should also be forgotten on the spot of the removed tile!");
    }

    @Test
    @DisplayName("A field next to two completed castles on one tile scores each castle once.")
    void testTwoCompleteCastlesOnOneTile() {
        Grid grid = new Grid(1, 5, ALLOW_ENCLAVES);
        place(grid, TileType.CastleSides, TileRotation.UP, 0, 1); // its south castle closes the castle of the foundation
        place(grid, TileType.CastleWall, TileRotation.UPSIDE_DOWN, 0, 0); // closes its north castle

        FieldsPattern fields = new FieldsPattern(grid.getSpot(0, 1), GridDirection.EAST);

        assertEquals(6, fields.getPatternScore(), "Fields should score 3 for each of the two castles on the tile!");
    }

    private void place(Grid grid, TileType type, TileRotation rotation, int x, int y) {
        Tile tile = new Tile(type);
        tile.rotateTo(rotation);
        assertTrue(grid.place(x, y, tile), "Tile " + type + " should be placeable at " + x + "|" + y + "!");
    }
}
