import { Cell } from "./Cell";
import { Maze } from "./Maze";

export class BfsFinder {
  path(maze: Maze, from: Cell, to: Cell): Cell[] {
    if (!maze.open(from) || !maze.open(to)) return [];

    const queue = [from];
    const parents = new Map<string, Cell | null>([[from.key(), null]]);

    for (let head = 0; head < queue.length; head += 1) {
      const current = queue[head];
      if (current.equals(to)) break;

      for (const neighbour of maze.neighbours(current)) {
        if (parents.has(neighbour.key())) continue;
        parents.set(neighbour.key(), current);
        queue.push(neighbour);
      }
    }

    if (!parents.has(to.key())) return [];

    const reversedPath: Cell[] = [];
    let current: Cell | null = to;
    while (current) {
      reversedPath.push(current);
      current = parents.get(current.key()) ?? null;
    }
    return reversedPath.reverse();
  }
}
