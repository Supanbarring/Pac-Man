package Elements;

/**
 * Layout Class:
 * This class is an interface consisting of all the length constants that will be used for the game.
 * The Layout interface defines the constants related to the game's layout and dimensions
 */

public interface Layout {
    // Game window dimensions
    int STAGE_WIDTH = 800; // Stage width in pixels
    int STAGE_HEIGHT = 500; // Stage height in pixels

    // Offset for top space
    int BACKGROUND_OFFSET = 42; // Space reserved for score tracking

    // Grid dimensions
    int NUM_COLUMNS = 28; // Number of columns
    int NUM_ROWS = 31; // Number of rows

    // Dynamically calculated tile size
    double TILE_SIZE = Math.min(
            (double) STAGE_WIDTH / NUM_COLUMNS,
            (double) (STAGE_HEIGHT - BACKGROUND_OFFSET) / NUM_ROWS
    );

    // Centering offsets (for precise alignment)
    double EXTRA_HORIZONTAL_PADDING = (STAGE_WIDTH - TILE_SIZE * NUM_COLUMNS) / 2;
    double EXTRA_VERTICAL_PADDING = (STAGE_HEIGHT - BACKGROUND_OFFSET - TILE_SIZE * NUM_ROWS) / 2;
}
