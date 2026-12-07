import { useMemo } from "react";
import { Cell } from "../../core/Cell";
import { Maze } from "../../core/Maze";

interface MazeFloorProps {
  readonly maze: Maze;
}

export function MazeFloor({ maze }: MazeFloorProps) {
  const tiles = useMemo(
    () =>
      Array.from({ length: maze.height() * maze.width() }, (_, index) => {
        const row = Math.floor(index / maze.width());
        const col = index % maze.width();
        const cell = new Cell(row, col);
        return {
          cell,
          x: col - (maze.width() - 1) / 2,
          z: row - (maze.height() - 1) / 2,
          symbol: maze.symbol(cell),
        };
      }),
    [maze],
  );

  return (
    <group>
      <mesh position={[0, -0.22, 0]} receiveShadow>
        <boxGeometry args={[maze.width() + 1.5, 0.18, maze.height() + 1.5]} />
        <meshStandardMaterial color="#10191c" roughness={0.82} metalness={0.16} />
      </mesh>
      {tiles.map(({ cell, x, z, symbol }) => {
        const isStart = symbol === "S";
        const isExit = symbol === "E";
        const isWall = symbol === "#";
        const color = isStart
          ? "#214b3c"
          : isExit
            ? "#563f1b"
            : isWall
              ? "#1b282b"
              : (cell.row + cell.col) % 2 === 0
                ? "#202d30"
                : "#253336";

        return (
          <mesh
            key={cell.key()}
            position={[x, isWall ? -0.065 : -0.075, z]}
            receiveShadow
          >
            <boxGeometry args={[0.96, 0.12, 0.96]} />
            <meshStandardMaterial
              color={color}
              roughness={isStart || isExit ? 0.38 : 0.72}
              metalness={isStart || isExit ? 0.24 : 0.12}
            />
          </mesh>
        );
      })}
    </group>
  );
}
