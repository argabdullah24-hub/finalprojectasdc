import { useLayoutEffect } from "react";
import { useThree } from "@react-three/fiber";
import { OrthographicCamera as ThreeOrthographicCamera } from "three";
import { Maze } from "../../core/Maze";

interface CameraControllerProps {
  readonly maze: Maze;
}

export function CameraController({ maze }: CameraControllerProps) {
  const { camera, size } = useThree();

  useLayoutEffect(() => {
    if (!(camera instanceof ThreeOrthographicCamera)) return;

    const aspect = Math.max(size.width / Math.max(size.height, 1), 0.1);
    const viewHeight = Math.max(maze.height() + 1.6, (maze.width() + 1.6) / aspect);
    const viewWidth = viewHeight * aspect;

    camera.left = -viewWidth / 2;
    camera.right = viewWidth / 2;
    camera.top = viewHeight / 2;
    camera.bottom = -viewHeight / 2;
    camera.position.set(0, Math.max(16, maze.width() * 2), 0);
    camera.up.set(0, 0, -1);
    camera.lookAt(0, 0, 0);
    camera.updateProjectionMatrix();
    camera.updateMatrixWorld();
  }, [camera, maze, size.height, size.width]);

  return null;
}
