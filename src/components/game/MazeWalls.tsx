import { useMemo } from "react";
import { Cell } from "../../core/Cell";
import { Maze } from "../../core/Maze";

interface MazeWallsProps {
  readonly maze: Maze;
}

export function MazeWalls({ maze }: MazeWallsProps) {
  const walls = useMemo(() => {
    const result: { cell: Cell; x: number; z: number }[] = [];
    for (let row = 0; row < maze.height(); row += 1) {
      for (let col = 0; col < maze.width(); col += 1) {
        const cell = new Cell(row, col);
        if (maze.symbol(cell) === "#") {
          result.push({
            cell,
            x: col - (maze.width() - 1) / 2,
            z: row - (maze.height() - 1) / 2,
          });
        }
      }
    }
    return result;
  }, [maze]);

  return (
    <group>
      {walls.map(({ cell, x, z }) => (
        <group key={cell.key()} position={[x, 0, z]}>
          <mesh position={[0, 0.52, 0]} castShadow receiveShadow>
            <boxGeometry args={[0.94, 1.08, 0.94]} />
            <meshStandardMaterial
              color="#263538"
              roughness={0.32}
              metalness={0.42}
            />
          </mesh>
        </group>
      ))}
    </group>
  );
}
