package carcassonne.model.grid;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import carcassonne.model.Player;
import carcassonne.model.ai.AbstractCarcassonneMove;
import carcassonne.model.ai.TemporaryTile;
import carcassonne.model.ai.ZeroSumMove;
import carcassonne.model.terrain.TerrainType;
import carcassonne.model.tile.Tile;
import carcassonne.model.tile.TileRotation;
import carcassonne.model.tile.TileType;
import carcassonne.settings.GameSettings;

/**
 * The playing grid class.
 * @author Timur Saglam
 */
public class Grid {
    private static final TileType FOUNDATION_TYPE = TileType.CastleWallRoad;
    private final int width;
    private final int height;
    private final GridSpot[][] spots;
    private GridSpot foundation;
    private final boolean allowEnclaves;

    /**
     * Basic constructor
     * @param width is the grid width.
     * @param height is the grid height.
     * @param allowEnclaves determines if it is legal to enclose free spots.
     */
    public Grid(int width, int height, boolean allowEnclaves) {
        this.width = width;
        this.height = height;
        this.allowEnclaves = allowEnclaves;
        spots = new GridSpot[width][height];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                spots[x][y] = new GridSpot(this, x, y);
            }
        }
        placeFoundation(FOUNDATION_TYPE);
    }

    /**
     * Returns list of all patterns on the grid.
     * @return the list of patterns.
     */
    public List<GridPattern> getAllPatterns() {
        List<GridPattern> patterns = new LinkedList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (spots[x][y].isOccupied()) {
                    patterns.addAll(spots[x][y].createPatternList());
                }
            }
        }
        patterns.forEach(GridPattern::removeTileTags);  // IMPORTANT
        return patterns;
    }

    /**
     * Returns the spot of the first tile of round, the foundation tile.
     * @return the grid spot.
     */
    public GridSpot getFoundation() {
        return foundation;
    }

    /**
     * Getter for the grid height.
     * @return the height
     */
    public int getHeight() {
        return height;
    }

    /**
     * Method checks for potentially modified patterns on the grid.
     * @param spot is the spot of the last placed tile.
     * @return the list of the modified patterns.
     */
    public Collection<GridPattern> getModifiedPatterns(GridSpot spot) {
        checkParameters(spot);
        if (spot.isFree()) {
            throw new IllegalArgumentException("Can't check for patterns on an free grid space");
        }
        Collection<GridPattern> modifiedPatterns = spot.createPatternList();
        modifiedPatterns.forEach(GridPattern::removeTileTags); // VERY IMPORTANT!
        return modifiedPatterns; // get patterns.
    }

    /**
     * Returns the neighbor of a specific {@link GridSpot} in a specific direction or null of there is none.
     * @param spot is the {@link GridSpot} from which the neighbor is requested.
     * @param direction is the {@link GridDirection} where the neighbor is.
     * @return the neighboring {@link GridSpot} or null if there is no tile placed.
     */
    public GridSpot getNeighbor(GridSpot spot, GridDirection direction) {
        List<GridSpot> neighbors = getNeighbors(spot, direction);
        if (neighbors.isEmpty()) {
            return null; // return null if tile not placed or not on grid.
        }
        return neighbors.getFirst();
    }

    /**
     * Returns a list of neighbors of a specific {@link GridSpot} in specific directions.
     * @param spot is the specific {@link GridSpot}.
     * @param allowEmptySpots determines whether empty spots are included or not.
     * @param directions determines the directions where we check for neighbors. If no directions are given, the default
     * {@link GridDirection#neighbors()} is used.
     * @return the list of any neighboring {@link GridSpot}.
     */
    public List<GridSpot> getNeighbors(GridSpot spot, boolean allowEmptySpots, List<GridDirection> directions) {
        checkParameters(spot);
        ArrayList<GridSpot> neighbors = new ArrayList<>();
        for (GridDirection direction : directions) {
            int newX = direction.getX() + spot.getX();
            int newY = direction.getY() + spot.getY();
            if (isOnGrid(newX, newY) && (allowEmptySpots || spots[newX][newY].isOccupied())) {
                neighbors.add(spots[newX][newY]); // return calculated neighbor if valid:
            }
        }
        return neighbors;
    }

    /**
     * Returns a collection all possible and legal moves.
     * @param tile is the tile that is placed during the move.
     * @param player is the player that conducts the move.
     * @param settings are the game settings.
     * @return the collection of all moves.
     */
    public Collection<? extends AbstractCarcassonneMove> getPossibleMoves(Tile tile, Player player, GameSettings settings) {
        checkParameters(tile);
        List<GridSpot> candidateSpots = new ArrayList<>(); // free spots next to a tile, found once for all rotations!
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (spots[x][y].isFree() && !getNeighbors(spots[x][y], false, GridDirection.directNeighbors()).isEmpty()) {
                    candidateSpots.add(spots[x][y]);
                }
            }
        }
        Map<GridSpot, Collection<GridPattern>> freeSpotPatternsBySpot = new HashMap<>(); // the same for every rotation and meeple!
        List<ZeroSumMove> possibleMoves = new ArrayList<>();
        for (TileRotation rotation : tile.getPossibleRotations()) {
            tile.rotateTo(rotation);
            for (GridSpot spot : candidateSpots) {
                possibleMoves.addAll(movesForGridSpot(player, spot, tile, settings, freeSpotPatternsBySpot));
            }
        }
        possibleMoves.sort(Comparator.naturalOrder());
        return possibleMoves.reversed();
    }

    /**
     * Safe getter for tiles.
     * @param x is the x coordinate
     * @param y is the y coordinate
     * @return the spot
     * @throws IllegalArgumentException if the requested tile is out of grid.
     */
    public GridSpot getSpot(int x, int y) {
        checkParameters(x, y);
        return spots[x][y];
    }

    /**
     * Getter for the grid width.
     * @return the width
     */
    public int getWidth() {
        return width;
    }

    /**
     * Checks whether a spot on the grid would close free spots off in a direction if a tile would be placed there.
     * @param spot is the spot.
     * @param direction is the direction.
     * @return true if it does.
     */
    public boolean isClosingFreeSpotsOff(GridSpot spot, GridDirection direction) {
        boolean[][] visitedPositions = new boolean[width][height];
        visitedPositions[spot.getX()][spot.getY()] = true; // mark starting point as visited
        return !findBoundary(spot, direction, visitedPositions); // start recursion
    }

    /**
     * Checks whether the grid is full.
     * @return true if full.
     */
    public boolean isFull() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                if (spots[x][y].isFree()) {
                    return false; // grid is not full if one position is free
                }
            }
        }
        return true;
    }

    /**
     * Tries to place a tile on a spot on the grid.
     * @param x is the x coordinate
     * @param y is the y coordinate
     * @param tile is the tile to place
     * @return true if it was successful, false if spot is occupied.
     */
    public boolean place(int x, int y, Tile tile) {
        checkParameters(x, y);
        checkParameters(tile);
        return spots[x][y].place(tile, allowEnclaves);
    }

    private void checkParameters(GridSpot spot) {
        if (spot == null) {
            throw new IllegalArgumentException("Spot can't be null!");
        }
        if (!spots[spot.getX()][spot.getY()].equals(spot)) {
            throw new IllegalArgumentException("Spot is not on the grid!");
        }
    }

    /**
     * Error checker method for other methods in this class. It just checks whether specific coordinates are on the grid and
     * throws an error if not.
     * @param x is the x coordinate
     * @param y is the y coordinate
     */
    private void checkParameters(int x, int y) {
        if (!isOnGrid(x, y)) {
            throw new IllegalArgumentException("tile coordinates are out of grid: x=" + x + " & y=" + y);
        }
    }

    /**
     * Error checker method for other methods in this class. It just checks whether specific tile is not null.
     * @param tile the tile to check
     */
    private void checkParameters(Tile tile) {
        if (tile == null) {
            throw new IllegalArgumentException("Tile can't be null.");
        }
        if (tile.getType() == TileType.Null) {
            throw new IllegalArgumentException("Tile from type TileType.Null can't be placed.");
        }
    }

    // method tries to find a path of free grid spaces to the grid border.
    private boolean findBoundary(GridSpot spot, GridDirection direction, boolean[][] visitedPositions) {
        int newX = direction.getX() + spot.getX(); // get coordinates
        int newY = direction.getY() + spot.getY(); // of free space
        if (!isOnGrid(newX, newY)) { // if not on grid
            return true; // found boundary
        }
        if (spots[newX][newY].isFree() && !visitedPositions[newX][newY]) { // if not visited
            visitedPositions[newX][newY] = true; // mark as visited
            for (GridDirection newDirection : GridDirection.directNeighbors()) { // recursion
                if (findBoundary(spots[newX][newY], newDirection, visitedPositions)) {
                    return true; // found boundary
                }
            }
        }
        return false; // has not found boundary
    }

    private List<GridSpot> getNeighbors(GridSpot spot, GridDirection direction) {
        return getNeighbors(spot, false, List.of(direction));
    }

    /**
     * Method checks for patterns on a specific grid spot if it is occupied, on its direct neighbors, on the monasteries of
     * its indirect (diagonal) neighbors, and on all tiles of the castles touching the spot, since the fields adjacent to a
     * castle score more once it is completed.
     * @param spot is the spot to be checked.
     * @return the list of the patterns.
     */
    private Collection<GridPattern> getLocalPatterns(GridSpot spot) {
        Collection<GridPattern> gridPatterns = new ArrayList<>();
        if (spot.isOccupied()) {
            gridPatterns.addAll(spot.createPatternList());
        }
        for (GridSpot neighbor : getNeighbors(spot, false, GridDirection.directNeighbors())) {
            gridPatterns.addAll(neighbor.createPatternList());
        }
        // a monastery also scores diagonal tiles, which the direct neighbors miss while both spots between are free!
        getNeighbors(spot, false, GridDirection.indirectNeighbors()).forEach(it -> GridSpot.addPatternIfMonastery(it, gridPatterns));
        List<GridPattern> castles = gridPatterns.stream().filter(it -> it.getType() == TerrainType.CASTLE && it.isTouching(spot)).toList();
        for (GridPattern castle : castles) {
            for (GridSpot castleSpot : castle.containedSpots) {
                gridPatterns.addAll(castleSpot.createPatternList()); // fields next to the castle, other patterns stay so their tags get removed!
            }
        }
        gridPatterns.forEach(GridPattern::removeTileTags); // VERY IMPORTANT!
        return gridPatterns; // get patterns.
    }

    /**
     * Checks whether specific coordinates are on the grid.
     * @param x is the x coordinate
     * @param y is the y coordinate
     * @return true if it is on the grid.
     */
    private boolean isOnGrid(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    private List<ZeroSumMove> movesForGridSpot(Player player, GridSpot spot, Tile originalTile, GameSettings settings,
            Map<GridSpot, Collection<GridPattern>> freeSpotPatternsBySpot) {
        List<ZeroSumMove> possibleMoves = new ArrayList<>();
        if (spot.isPlaceable(originalTile, allowEnclaves)) {
            Collection<GridPattern> freeSpotPatterns = freeSpotPatternsBySpot.computeIfAbsent(spot, this::getLocalPatterns); // before placing!
            TemporaryTile tile = new TemporaryTile(originalTile, originalTile.getRotation());
            spot.place(tile, allowEnclaves);
            Collection<GridPattern> placedTilePatterns = getLocalPatterns(spot); // the same for every meeple!
            possibleMoves.add(new ZeroSumMove(tile, player, settings, freeSpotPatterns, placedTilePatterns));
            if (player.hasFreeMeeples()) {
                for (GridDirection position : GridDirection.values()) {
                    if (tile.hasMeepleSpot(position) && settings.getMeepleRule(tile.getTerrain(position))) {
                        GridPattern joinedPattern = spot.createPattern(position); // checks the placement and values the move!
                        if (joinedPattern.allowsPlacingMeeple(player, settings)) {
                            possibleMoves.add(new ZeroSumMove(tile, position, joinedPattern, player, settings, freeSpotPatterns, placedTilePatterns));
                        }
                    }
                }
            }
            spot.removeTile();
        }
        return possibleMoves;
    }

    /**
     * Places a specific tile in the middle of the grid.
     * @param tileType is the type of that specific tile.
     */
    private void placeFoundation(TileType tileType) {
        int centerX = (width - 1) / 2;
        int centerY = (height - 1) / 2;
        foundation = spots[centerX][centerY];
        foundation.forcePlacement(new Tile(tileType));
    }
}