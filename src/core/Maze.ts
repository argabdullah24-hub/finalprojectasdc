import { Cell } from "./Cell";
import { DIRECTIONS } from "./directions";

export class Maze {
  readonly rows: readonly string[];
  readonly start: Cell;
  readonly exit: Cell;

  constructor(lines: readonly string[]) {
    if (lines.length === 0 || lines[0].length === 0) {
      throw new Error("Maze must contain at least one non-empty row.");
    }

    const width = lines[0].length;
    let start: Cell | undefined;
    let exit: Cell | undefined;

    for (let row = 0; row < lines.length; row += 1) {
      const line = lines[row];
      if (line.length !== width || !/^[.#SE]+$/.test(line)) {
        throw new Error("Maze rows must be rectangular and use only #, ., S, or E.");
      }

      for (let col = 0; col < line.length; col += 1) {
        const symbol = line[col];
        if (symbol === "S") {
          if (start) throw new Error("Maze must contain exactly one start.");
          start = new Cell(row, col);
        }
        if (symbol === "E") {
          if (exit) throw new Error("Maze must contain exactly one exit.");
          exit = new Cell(row, col);
        }
      }
    }

    if (!start || !exit) {
      throw new Error("Maze must contain exactly one start and one exit.");
    }

    this.rows = Object.freeze([...lines]);
    this.start = start;
    this.exit = exit;
  }

  height(): number {
    return this.rows.length;
  }

  width(): number {
    return this.rows[0].length;
  }

  open(cell: Cell): boolean {
    return (
      Number.isInteger(cell.row) &&
      Number.isInteger(cell.col) &&
      cell.row >= 0 &&
      cell.row < this.height() &&
      cell.col >= 0 &&
      cell.col < this.width() &&
      this.rows[cell.row][cell.col] !== "#"
    );
  }

  neighbours(cell: Cell): Cell[] {
    if (!this.open(cell)) return [];

    return DIRECTIONS
      .map(({ dr, dc }) => cell.offset(dr, dc))
      .filter((next) => this.open(next));
  }

  symbol(cell: Cell): string | undefined {
    if (cell.row < 0 || cell.row >= this.height() || cell.col < 0 || cell.col >= this.width()) {
      return undefined;
    }
    return this.rows[cell.row][cell.col];
  }
}
