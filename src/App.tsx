import { useCallback, useState } from "react";
import { GameLayout } from "./components/layout/GameLayout";
import { DEMO_MAZE } from "./data/demoMaze";
import { DIRECTION_VECTORS } from "./core/directions";
import { useGame } from "./hooks/useGame";
import { useKeyboard } from "./hooks/useKeyboard";
import { useSoundEffects } from "./hooks/useSoundEffects";
import type { Direction } from "./types/game";
import "./styles/global.css";
import "./styles/layout.css";
import "./styles/game.css";

export default function App() {
  const game = useGame(DEMO_MAZE);
  const [facingDirection, setFacingDirection] = useState<Direction>("up");
  const [soundEnabled, setSoundEnabled] = useState(true);
  const { playStep, playBlocked, playVictory, playRestart } = useSoundEffects(soundEnabled);

  const restart = useCallback(() => {
    game.restart();
    setFacingDirection("up");
    playRestart();
  }, [game.restart, playRestart]);

  const toggleSound = useCallback(() => {
    setSoundEnabled((enabled) => !enabled);
  }, []);

  const move = useCallback(
    (direction: Direction) => {
      if (game.snapshot.won) return;
      const result = game.move(direction);
      if (result === undefined) return;
      setFacingDirection(direction);
      if (!result) {
        playBlocked();
        return;
      }

      playStep();
      const { dr, dc } = DIRECTION_VECTORS[direction];
      if (game.snapshot.player.offset(dr, dc).equals(DEMO_MAZE.exit)) {
        playVictory();
      }
    },
    [game.move, game.snapshot.player, game.snapshot.won, playBlocked, playStep, playVictory],
  );

  useKeyboard(move, restart);

  return (
    <GameLayout
      maze={DEMO_MAZE}
      player={game.snapshot.player}
      hintCell={game.hintCell}
      moves={game.snapshot.moves}
      elapsedSeconds={game.elapsedSeconds}
      message={game.message}
      won={game.snapshot.won}
      isAnimating={game.isAnimating}
      facingDirection={facingDirection}
      collisionId={game.collisionId}
      collisionDirection={game.collisionDirection}
      soundEnabled={soundEnabled}
      onMove={move}
      onHint={game.showHint}
      onRestart={restart}
      onToggleSound={toggleSound}
      onAnimationComplete={game.finishAnimation}
    />
  );
}
