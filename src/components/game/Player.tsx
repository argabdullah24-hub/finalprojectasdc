import { useEffect, useMemo, useRef } from "react";
import { useFrame } from "@react-three/fiber";
import { useGLTF } from "@react-three/drei";
import { AnimationMixer, Box3, Group, Mesh, Vector3 } from "three";
import { Cell } from "../../core/Cell";
import { Maze } from "../../core/Maze";
import type { Direction } from "../../types/game";

const MODEL_URL = new URL("../../../model/source/model.glb", import.meta.url).href;

interface PlayerProps {
  readonly cell: Cell;
  readonly maze: Maze;
  readonly isAnimating: boolean;
  readonly facingDirection: Direction;
  readonly collisionId: number;
  readonly collisionDirection: Direction;
  readonly onAnimationComplete: () => void;
}

const FACING_ANGLES: Readonly<Record<Direction, number>> = {
  up: Math.PI,
  down: 0,
  left: -Math.PI / 2,
  right: Math.PI / 2,
};

const COLLISION_VECTORS: Readonly<Record<Direction, readonly [number, number]>> = {
  up: [0, -1],
  down: [0, 1],
  left: [-1, 0],
  right: [1, 0],
};

export function Player({
  cell,
  maze,
  isAnimating,
  facingDirection,
  collisionId,
  collisionDirection,
  onAnimationComplete,
}: PlayerProps) {
  const group = useRef<Group>(null);
  const body = useRef<Group>(null);
  const targetKey = useRef<string | null>(null);
  const notifiedKey = useRef<string | null>(null);
  const previousCollisionId = useRef(collisionId);
  const collisionStartedAt = useRef<number | null>(null);
  const { scene, animations } = useGLTF(MODEL_URL);
  const mixer = useMemo(() => new AnimationMixer(scene), [scene]);
  const walkClip = useMemo(() => {
    const clip = animations[0]?.clone();
    if (!clip) return null;
    clip.tracks = clip.tracks.filter((track) => !track.name.includes("morphTargetInfluences"));
    clip.resetDuration();
    return clip;
  }, [animations]);
  const walkAction = useMemo(
    () => (walkClip ? mixer.clipAction(walkClip) : null),
    [mixer, walkClip],
  );
  const fit = useMemo(() => {
    const bounds = new Box3().setFromObject(scene);
    const size = bounds.getSize(new Vector3());
    const center = bounds.getCenter(new Vector3());
    const scale = size.y > 0 ? 0.9 / size.y : 0.5;

    return {
      scale,
      offset: [-center.x, -bounds.min.y, -center.z] as const,
    };
  }, [scene]);

  useEffect(() => {
    scene.traverse((object) => {
      if (object instanceof Mesh) {
        object.castShadow = true;
        object.receiveShadow = true;
      }
    });
  }, [scene]);

  useEffect(() => {
    if (!walkAction) return;
    walkAction.reset().fadeIn(0.12).play();
    walkAction.setEffectiveTimeScale(isAnimating ? 1.15 : 0.14);
  }, [isAnimating, walkAction]);

  useEffect(
    () => () => {
      mixer.stopAllAction();
    },
    [mixer],
  );

  useFrame((state, delta) => {
    mixer.update(delta);
    if (!group.current) return;
    if (!body.current) return;

    const key = cell.key();
    const targetX = cell.col - (maze.width() - 1) / 2;
    const targetZ = cell.row - (maze.height() - 1) / 2;

    if (targetKey.current === null) {
      group.current.position.set(targetX, 0, targetZ);
      targetKey.current = key;
    } else {
      if (targetKey.current !== key) targetKey.current = key;

      const blend = 1 - Math.exp(-delta * 10);
      group.current.position.x += (targetX - group.current.position.x) * blend;
      group.current.position.z += (targetZ - group.current.position.z) * blend;
      group.current.position.y = isAnimating
        ? Math.abs(Math.sin(state.clock.elapsedTime * 14)) * 0.035
        : 0;

      const distance = Math.hypot(
        targetX - group.current.position.x,
        targetZ - group.current.position.z,
      );
      if (distance < 0.025) {
        group.current.position.set(targetX, 0, targetZ);
        if (notifiedKey.current !== key) {
          notifiedKey.current = key;
          onAnimationComplete();
        }
      }
    }

    const targetAngle = FACING_ANGLES[facingDirection];
    const angleDelta = Math.atan2(
      Math.sin(targetAngle - body.current.rotation.y),
      Math.cos(targetAngle - body.current.rotation.y),
    );
    body.current.rotation.y += angleDelta * (1 - Math.exp(-delta * 12));

    if (collisionId !== previousCollisionId.current) {
      previousCollisionId.current = collisionId;
      collisionStartedAt.current = state.clock.elapsedTime;
    }

    const elapsed = collisionStartedAt.current === null
      ? Infinity
      : state.clock.elapsedTime - collisionStartedAt.current;
    const [worldDx, worldDz] = COLLISION_VECTORS[collisionDirection];
    const facingAngle = FACING_ANGLES[facingDirection];
    const dx = Math.cos(facingAngle) * worldDx - Math.sin(facingAngle) * worldDz;
    const dz = Math.sin(facingAngle) * worldDx + Math.cos(facingAngle) * worldDz;
    const recoil = elapsed < 0.42
      ? Math.sin(Math.min(elapsed / 0.09, 1) * Math.PI / 2) *
        Math.exp(-Math.max(0, elapsed - 0.09) * 11)
      : 0;
    const shake = elapsed < 0.32 ? Math.sin(elapsed * 58) * Math.exp(-elapsed * 13) : 0;

    body.current.position.set(
      dx * recoil * 0.085 + dz * shake * 0.018,
      0,
      dz * recoil * 0.085 - dx * shake * 0.018,
    );
    body.current.rotation.x = dz * recoil * 0.13;
    body.current.rotation.z = -dx * recoil * 0.13;
  });

  return (
    <group ref={group}>
      <group ref={body}>
        <pointLight
          position={[0, 1.15, 0]}
          color="#f3d9a1"
          intensity={0.45}
          distance={2.2}
          decay={2}
        />
        <group position={fit.offset} scale={fit.scale}>
          <primitive object={scene} />
        </group>
      </group>
    </group>
  );
}
