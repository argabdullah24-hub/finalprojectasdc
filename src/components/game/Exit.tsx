import { Cell } from "../../core/Cell";
import { Maze } from "../../core/Maze";

interface ExitProps {
  readonly cell: Cell;
  readonly maze: Maze;
}

export function Exit({ cell, maze }: ExitProps) {
  const x = cell.col - (maze.width() - 1) / 2;
  const z = cell.row - (maze.height() - 1) / 2;

  return (
    <group position={[x, 0, z]}>
      <mesh position={[0, 0.02, 0]}>
        <cylinderGeometry args={[0.34, 0.34, 0.06, 32]} />
        <meshStandardMaterial color="#b58a43" roughness={0.3} metalness={0.72} />
      </mesh>
      <mesh position={[0, 0.059, 0]} rotation={[-Math.PI / 2, 0, 0]}>
        <torusGeometry args={[0.255, 0.027, 8, 32]} />
        <meshStandardMaterial color="#f2d594" emissive="#6f4a16" emissiveIntensity={0.22} />
      </mesh>
      <mesh
        position={[0, 0.13, 0]}
        rotation={[0, Math.PI / 4, 0]}
        castShadow
      >
        <boxGeometry args={[0.16, 0.12, 0.16]} />
        <meshStandardMaterial color="#f0cd7a" roughness={0.24} metalness={0.68} />
      </mesh>
    </group>
  );
}
