import type { Direction } from "../../types/game";

interface MovementControlsProps {
  readonly disabled: boolean;
  readonly onMove: (direction: Direction) => void;
}

const CONTROL_BUTTONS: readonly {
  direction: Direction;
  label: string;
  symbol: string;
  position: string;
}[] = [
  { direction: "up", label: "Move up", symbol: "↑", position: "control-up" },
  { direction: "left", label: "Move left", symbol: "←", position: "control-left" },
  { direction: "down", label: "Move down", symbol: "↓", position: "control-down" },
  { direction: "right", label: "Move right", symbol: "→", position: "control-right" },
];

export function MovementControls({ disabled, onMove }: MovementControlsProps) {
  return (
    <div className="movement-pad" role="group" aria-label="Movement controls">
      {CONTROL_BUTTONS.map(({ direction, label, symbol, position }) => (
        <button
          className={`move-button ${position}`}
          type="button"
          key={direction}
          aria-label={label}
          onClick={() => onMove(direction)}
          disabled={disabled}
        >
          {symbol}
        </button>
      ))}
    </div>
  );
}
