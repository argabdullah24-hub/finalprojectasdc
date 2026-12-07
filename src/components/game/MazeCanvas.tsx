import { useEffect, useState } from "react";
import { Canvas } from "@react-three/fiber";
import { Cell } from "../../core/Cell";
import { Maze } from "../../core/Maze";
import type { Direction } from "../../types/game";
import { MazeScene } from "./MazeScene";

interface MazeCanvasProps {
  readonly maze: Maze;
  readonly player: Cell;
  readonly hintCell: Cell | null;
  readonly isAnimating: boolean;
  readonly won: boolean;
  readonly moves: number;
  readonly elapsedSeconds: number;
  readonly facingDirection: Direction;
  readonly collisionId: number;
  readonly collisionDirection: Direction;
  readonly onAnimationComplete: () => void;
}

function formatTime(seconds: number): string {
  const minutes = Math.floor(seconds / 60);
  const remainder = seconds % 60;
  return `${minutes}:${remainder.toString().padStart(2, "0")}`;
}

export function MazeCanvas({
  maze,
  player,
  hintCell,
  isAnimating,
  won,
  moves,
  elapsedSeconds,
  facingDirection,
  collisionId,
  collisionDirection,
  onAnimationComplete,
}: MazeCanvasProps) {
  const [isShaking, setIsShaking] = useState(false);

  useEffect(() => {
    if (collisionId === 0) return undefined;

    setIsShaking(true);
    const timeout = window.setTimeout(() => setIsShaking(false), 280);
    return () => window.clearTimeout(timeout);
  }, [collisionId]);

  return (
    <div className={`maze-canvas${isShaking ? " is-shaking" : ""}`}>
      <Canvas
        shadows
        dpr={[1, 1.25]}
        gl={{
          antialias: true,
          alpha: false,
          powerPreference: "high-performance",
        }}
        camera={{ position: [0, 20, 0], near: 0.1, far: 100 }}
        aria-label="Top-down 3D maze"
      >
        <color attach="background" args={["#0c1215"]} />
        <MazeScene
          maze={maze}
          player={player}
          hintCell={hintCell}
          isAnimating={isAnimating}
          facingDirection={facingDirection}
          collisionId={collisionId}
          collisionDirection={collisionDirection}
          onAnimationComplete={onAnimationComplete}
        />
      </Canvas>
      {won && (
        <div className="victory-overlay" role="dialog" aria-modal="true">
          <div className="victory-card">
            <h2>Maze complete</h2>
            <p className="victory-stats">{moves} moves <span>·</span> {formatTime(elapsedSeconds)}</p>
          </div>
        </div>
      )}
    </div>
  );
}
