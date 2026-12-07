import { useCallback, useEffect, useRef, useState } from "react";
import { BfsFinder } from "../core/BfsFinder";
import { Cell } from "../core/Cell";
import { GameState } from "../core/GameState";
import { Maze } from "../core/Maze";
import { DIRECTION_VECTORS } from "../core/directions";
import type { Direction, GameMessage, GameSnapshot } from "../types/game";

export interface GameController {
  readonly snapshot: GameSnapshot;
  readonly hintCell: Cell | null;
  readonly message: GameMessage;
  readonly elapsedSeconds: number;
  readonly isAnimating: boolean;
  readonly collisionId: number;
  readonly collisionDirection: Direction;
  move(direction: Direction): boolean | undefined;
  showHint(): void;
  restart(): void;
  finishAnimation(): void;
}

export function useGame(maze: Maze): GameController {
  const gameRef = useRef<GameState | null>(null);
  if (!gameRef.current) gameRef.current = new GameState(maze);

  const game = gameRef.current;
  const [snapshot, setSnapshot] = useState(() => game.current());
  const snapshotRef = useRef(snapshot);
  const [hintCell, setHintCell] = useState<Cell | null>(null);
  const [message, setMessage] = useState<GameMessage>("ready");
  const [elapsedSeconds, setElapsedSeconds] = useState(0);
  const [timerStarted, setTimerStarted] = useState(false);
  const [isAnimating, setIsAnimating] = useState(false);
  const animationRef = useRef(false);
  const [collision, setCollision] = useState({
    id: 0,
    direction: "up" as Direction,
  });
  const startedAt = useRef<number | null>(null);
  const hintEnabled = useRef(false);
  const finder = useRef(new BfsFinder());

  useEffect(() => {
    if (!timerStarted || snapshot.won) return undefined;

    const timer = window.setInterval(() => {
      if (startedAt.current !== null) {
        setElapsedSeconds(Math.floor((Date.now() - startedAt.current) / 1000));
      }
    }, 250);
    return () => window.clearInterval(timer);
  }, [snapshot.won, timerStarted]);

  const move = useCallback(
    (direction: Direction) => {
      if (snapshotRef.current.won) return false;
      if (animationRef.current) return undefined;

      const { dr, dc } = DIRECTION_VECTORS[direction];
      const wasFirstMove = snapshotRef.current.moves === 0;
      if (!game.move(dr, dc)) {
        setCollision((current) => ({ id: current.id + 1, direction }));
        setMessage("invalid");
        return false;
      }

      const next = game.current();
      snapshotRef.current = next;
      setSnapshot(next);
      animationRef.current = true;
      setIsAnimating(true);
      if (wasFirstMove) {
        startedAt.current = Date.now();
        setTimerStarted(true);
      }

      if (next.won) {
        if (startedAt.current !== null) {
          setElapsedSeconds(Math.floor((Date.now() - startedAt.current) / 1000));
        }
        setHintCell(null);
        setMessage("won");
      } else if (hintEnabled.current) {
        const path = finder.current.path(maze, next.player, maze.exit);
        const nextHint = path[1] ?? null;
        setHintCell(nextHint);
        setMessage(nextHint ? "hint" : "no-route");
      } else {
        setMessage("exploring");
      }
      return true;
    },
    [game, maze],
  );

  const showHint = useCallback(() => {
    if (snapshotRef.current.won) {
      setMessage("won");
      return;
    }

    hintEnabled.current = true;
    const path = finder.current.path(maze, snapshotRef.current.player, maze.exit);
    const nextHint = path[1] ?? null;
    setHintCell(nextHint);
    setMessage(nextHint ? "hint" : "no-route");
  }, [maze]);

  const restart = useCallback(() => {
    game.reset();
    snapshotRef.current = game.current();
    animationRef.current = false;
    startedAt.current = null;
    hintEnabled.current = false;
    setSnapshot(game.current());
    setHintCell(null);
    setMessage("restarted");
    setElapsedSeconds(0);
    setTimerStarted(false);
    setIsAnimating(false);
  }, [game]);

  const finishAnimation = useCallback(() => {
    animationRef.current = false;
    setIsAnimating(false);
  }, []);

  return {
    snapshot,
    hintCell,
    message,
    elapsedSeconds,
    isAnimating,
    collisionId: collision.id,
    collisionDirection: collision.direction,
    move,
    showHint,
    restart,
    finishAnimation,
  };
}
