import { useEffect } from "react";
import type { Direction } from "../types/game";

const KEY_DIRECTIONS: Readonly<Record<string, Direction>> = {
  ArrowUp: "up",
  w: "up",
  W: "up",
  ArrowDown: "down",
  s: "down",
  S: "down",
  ArrowLeft: "left",
  a: "left",
  A: "left",
  ArrowRight: "right",
  d: "right",
  D: "right",
};

export function useKeyboard(
  move: (direction: Direction) => void,
  restart: () => void,
): void {
  useEffect(() => {
    const onKeyDown = (event: KeyboardEvent) => {
      const target = event.target;
      if (
        target instanceof HTMLElement &&
        (target.isContentEditable || ["INPUT", "TEXTAREA", "SELECT"].includes(target.tagName))
      ) {
        return;
      }

      if (event.key.toLowerCase() === "r") {
        event.preventDefault();
        if (!event.repeat) restart();
        return;
      }

      const direction = KEY_DIRECTIONS[event.key];
      if (!direction) return;
      event.preventDefault();
      if (!event.repeat) move(direction);
    };

    window.addEventListener("keydown", onKeyDown);
    return () => window.removeEventListener("keydown", onKeyDown);
  }, [move, restart]);
}
