import { Cell } from "../../core/Cell";
import { Maze } from "../../core/Maze";
import type { Direction, GameMessage } from "../../types/game";
import { MazeCanvas } from "../game/MazeCanvas";
import { Header } from "./Header";
import { Sidebar } from "./Sidebar";

interface GameLayoutProps {
  readonly maze: Maze;
  readonly player: Cell;
  readonly hintCell: Cell | null;
  readonly moves: number;
  readonly elapsedSeconds: number;
  readonly message: GameMessage;
  readonly won: boolean;
  readonly isAnimating: boolean;
  readonly facingDirection: Direction;
  readonly collisionId: number;
  readonly collisionDirection: Direction;
  readonly soundEnabled: boolean;
  readonly onMove: (direction: Direction) => void;
  readonly onHint: () => void;
  readonly onRestart: () => void;
  readonly onToggleSound: () => void;
  readonly onAnimationComplete: () => void;
}

export function GameLayout({
  maze,
  player,
  hintCell,
  moves,
  elapsedSeconds,
  message,
  won,
  isAnimating,
  facingDirection,
  collisionId,
  collisionDirection,
  soundEnabled,
  onMove,
  onHint,
  onRestart,
  onToggleSound,
  onAnimationComplete,
}: GameLayoutProps) {
  return (
    <div className="app-shell">
      <Header soundEnabled={soundEnabled} onToggleSound={onToggleSound} />
      <main className="game-shell">
        <MazeCanvas
          maze={maze}
          player={player}
          hintCell={hintCell}
          isAnimating={isAnimating}
          won={won}
          moves={moves}
          elapsedSeconds={elapsedSeconds}
          facingDirection={facingDirection}
          collisionId={collisionId}
          collisionDirection={collisionDirection}
          onAnimationComplete={onAnimationComplete}
        />
        <Sidebar
          moves={moves}
          elapsedSeconds={elapsedSeconds}
          message={message}
          won={won}
          movementDisabled={won || isAnimating}
          onMove={onMove}
          onHint={onHint}
          onRestart={onRestart}
        />
      </main>
    </div>
  );
}
