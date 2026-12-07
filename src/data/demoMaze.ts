import { Maze } from "../core/Maze";

export const DEMO_MAZE_ROWS = [
  "S..#...",
  ".#.#.#.",
  "...#.#.",
  ".#...#E",
  ".......",
] as const;

export const DEMO_MAZE = new Maze(DEMO_MAZE_ROWS);
