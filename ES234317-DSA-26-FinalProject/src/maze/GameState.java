/* 
ES234317-Algorithm and Data Structures
Semester Ganjil, 2024/2025
Group Capstone Project
Group #1
1 - 5026251172 - Irwan Maulana 1
2 - 5026251147 - Aryansyah Achmad Fathi Robbani 2
3 - 5026251189 - Arga Abdullah Firdhany 3
*/


package maze;
import java.util.List;

public final class GameState {
    private final Maze maze;
    private final PathFinder finder;
    private Cell player;
    private int moves;

    public GameState(Maze maze, PathFinder finder) {
        this.maze = maze;
        this.finder = finder;
        reset();
    }

    public Maze maze() { return maze; }
    public Cell player() { return player; }
    public int moves() { return moves; }
    public boolean won() { return player.equals(maze.exit()); }

    public void reset() {
        player = maze.start();
        moves = 0;
    }

    public boolean move(int dr, int dc) {

        if (won()) {
            return false;
        }

        Cell next = player.offset(dr, dc);

       
        if (!maze.neighbours(player).contains(next)) {
            return false;
        }

        player = next;
        moves++;

        return true;
    }

    public List<Cell> route() {
        return finder.path(maze, player, maze.exit());
    }
}
