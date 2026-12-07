export type Direction = "up" | "down" | "left" | "right";

export type GameMessage =
  | "ready"
  | "invalid"
  | "exploring"
  | "hint"
  | "no-route"
  | "won"
  | "restarted";

export interface GameSnapshot {
  readonly player: import("../core/Cell").Cell;
  readonly moves: number;
  readonly won: boolean;
}

export interface DirectionVector {
  readonly dr: number;
  readonly dc: number;
}
