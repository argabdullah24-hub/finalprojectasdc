export class Cell {
  constructor(
    readonly row: number,
    readonly col: number,
  ) {
    Object.freeze(this);
  }

  offset(dr: number, dc: number): Cell {
    return new Cell(this.row + dr, this.col + dc);
  }

  equals(other: Cell): boolean {
    return this.row === other.row && this.col === other.col;
  }

  key(): string {
    return `${this.row},${this.col}`;
  }
}
