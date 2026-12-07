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

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public final class BfsFinder implements PathFinder {
    @Override
    public List<Cell> path(Maze maze, Cell from, Cell to) {
        if (maze == null || from == null || to == null || !maze.open(from) || !maze.open(to)) {
            return List.of();
        }
        if (from.equals(to)) {
            return List.of(from);
        }

        Queue<Cell> frontier = new ArrayDeque<>();
        Set<Cell> discovered = new HashSet<>();
        Map<Cell, Cell> parent = new HashMap<>();

        frontier.add(from);
        discovered.add(from);

        while (!frontier.isEmpty()) {
            Cell current = frontier.remove();
            if (current.equals(to)) {
                break;
            }
            for (Cell next : maze.neighbours(current)) {
                if (!discovered.contains(next)) {
                    discovered.add(next);
                    parent.put(next, current);
                    frontier.add(next);
                }
            }
        }

        if (!discovered.contains(to)) {
            return List.of();
        }

        List<Cell> route = new ArrayList<>();
        for (Cell step = to; step != null; step = parent.get(step)) {
            route.add(step);
        }
        Collections.reverse(route);
        return List.copyOf(route);
    }
}