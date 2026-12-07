import { Cell } from "./Cell";
import { Maze } from "./Maze";
import type { GameSnapshot } from "../types/game";

export class GameState {
  private player: Cell;
  private moves = 0;

  constructor(private readonly maze: Maze) {
    this.player = maze.start;
  }

  move(dr: number, dc: number): boolean {
    if (this.won()) return false;

    const next = this.player.offset(dr, dc);
    if (!this.maze.neighbours(this.player).some((cell) => cell.equals(next))) {
      return false;
    }

    this.player = next;
    this.moves += 1;
    return true;
  }

  reset(): void {
    this.player = this.maze.start;
    this.moves = 0;
  }

  won(): boolean {
    return this.player.equals(this.maze.exit);
  }

  current(): GameSnapshot {
    return Object.freeze({
      player: this.player,
      moves: this.moves,
      won: this.won(),
    });
  }
}
