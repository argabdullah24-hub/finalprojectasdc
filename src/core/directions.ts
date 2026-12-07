import type { Direction, DirectionVector } from "../types/game";

export const DIRECTIONS: readonly DirectionVector[] = Object.freeze([
  Object.freeze({ dr: -1, dc: 0 }),
  Object.freeze({ dr: 1, dc: 0 }),
  Object.freeze({ dr: 0, dc: -1 }),
  Object.freeze({ dr: 0, dc: 1 }),
]);

export const DIRECTION_VECTORS: Readonly<Record<Direction, DirectionVector>> =
  Object.freeze({
    up: DIRECTIONS[0],
    down: DIRECTIONS[1],
    left: DIRECTIONS[2],
    right: DIRECTIONS[3],
  });
