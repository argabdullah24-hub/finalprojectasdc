import { Suspense, useRef } from "react";
import { ContactShadows, OrthographicCamera } from "@react-three/drei";
import { useFrame } from "@react-three/fiber";
import { Mesh } from "three";
import { Cell } from "../../core/Cell";
import { Maze } from "../../core/Maze";
import type { Direction } from "../../types/game";
import { CameraController } from "./CameraController";
import { Exit } from "./Exit";
import { MazeFloor } from "./MazeFloor";
import { MazeWalls } from "./MazeWalls";
import { Player } from "./Player";

interface MazeSceneProps {
  readonly maze: Maze;
  readonly player: Cell;
  readonly hintCell: Cell | null;
  readonly isAnimating: boolean;
  readonly facingDirection: Direction;
  readonly collisionId: number;
  readonly collisionDirection: Direction;
  readonly onAnimationComplete: () => void;
}

interface HintMarkerProps {
  readonly cell: Cell;
  readonly maze: Maze;
}

function HintMarker({ cell, maze }: HintMarkerProps) {
  const marker = useRef<Mesh>(null);
  const x = cell.col - (maze.width() - 1) / 2;
  const z = cell.row - (maze.height() - 1) / 2;

  useFrame(({ clock }) => {
    if (marker.current) {
      const pulse = 1 + Math.sin(clock.elapsedTime * 4) * 0.06;
      marker.current.scale.set(pulse, pulse, 1);
    }
  });

  return (
    <mesh
      ref={marker}
      position={[x, 0.045, z]}
      rotation={[-Math.PI / 2, 0, 0]}
    >
      <ringGeometry args={[0.32, 0.38, 32]} />
      <meshBasicMaterial
        color="#e4bd70"
        transparent
        opacity={0.92}
        depthWrite={false}
      />
    </mesh>
  );
}

export function MazeScene({
  maze,
  player,
  hintCell,
  isAnimating,
  facingDirection,
  collisionId,
  collisionDirection,
  onAnimationComplete,
}: MazeSceneProps) {
  return (
    <>
      <OrthographicCamera
        makeDefault
        position={[0, 20, 0]}
        up={[0, 0, -1]}
        near={0.1}
        far={100}
      />
      <CameraController maze={maze} />
      <hemisphereLight args={["#d2d6c6", "#101617", 1.05]} />
      <ambientLight color="#a6b8ad" intensity={0.84} />
      <directionalLight
        position={[-5, 11, -4]}
        color="#ffe4ad"
        intensity={2.7}
        castShadow
        shadow-mapSize-width={1024}
        shadow-mapSize-height={1024}
        shadow-camera-left={-7}
        shadow-camera-right={7}
        shadow-camera-top={7}
        shadow-camera-bottom={-7}
        shadow-radius={3}
        shadow-intensity={0.28}
        shadow-bias={-0.0002}
      />
      <pointLight
        position={[3, 5, -1]}
        color="#71a88b"
        intensity={7}
        distance={13}
        decay={2}
      />
      <MazeFloor maze={maze} />
      <MazeWalls maze={maze} />
      <Exit cell={maze.exit} maze={maze} />
      {hintCell && <HintMarker cell={hintCell} maze={maze} />}
      <Suspense fallback={null}>
        <Player
          cell={player}
          maze={maze}
          isAnimating={isAnimating}
          facingDirection={facingDirection}
          collisionId={collisionId}
          collisionDirection={collisionDirection}
          onAnimationComplete={onAnimationComplete}
        />
      </Suspense>
      <ContactShadows
        position={[0, -0.105, 0]}
        opacity={0.2}
        scale={12}
        blur={3}
        far={5}
        resolution={256}
      />
    </>
  );
}
