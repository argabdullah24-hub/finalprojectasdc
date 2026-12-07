import { GameActions } from "../ui/GameActions";
import { GameStats } from "../ui/GameStats";
import { GameStatus } from "../ui/GameStatus";
import { MovementControls } from "../ui/MovementControls";
import type { Direction, GameMessage } from "../../types/game";

interface SidebarProps {
  readonly moves: number;
  readonly elapsedSeconds: number;
  readonly message: GameMessage;
  readonly won: boolean;
  readonly movementDisabled: boolean;
  readonly onMove: (direction: Direction) => void;
  readonly onHint: () => void;
  readonly onRestart: () => void;
}

export function Sidebar({
  moves,
  elapsedSeconds,
  message,
  won,
  movementDisabled,
  onMove,
  onHint,
  onRestart,
}: SidebarProps) {
  return (
    <aside className="game-sidebar">
      <GameStats
        moves={moves}
        elapsedSeconds={elapsedSeconds}
      />
      <section className="movement-card">
        <MovementControls disabled={movementDisabled} onMove={onMove} />
      </section>
      <GameActions disabled={won} onHint={onHint} onRestart={onRestart} />
      <GameStatus message={message} />
    </aside>
  );
}
