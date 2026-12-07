import type { GameMessage } from "../../types/game";

interface GameStatusProps {
  readonly message: GameMessage;
}

const STATUS_COPY: Record<GameMessage, { title: string; detail: string }> = {
  ready: { title: "Ready", detail: "Find the exit." },
  invalid: { title: "Blocked", detail: "That tile is a wall." },
  exploring: { title: "Moving", detail: "Keep going." },
  hint: { title: "Hint", detail: "Follow the highlighted tile." },
  "no-route": { title: "No route", detail: "Restart the maze." },
  won: { title: "Exit reached", detail: "Maze complete." },
  restarted: { title: "Restarted", detail: "Back at the start." },
};

const STATUS_MARKS: Record<GameMessage, string> = {
  ready: "✳",
  invalid: "↗",
  exploring: "✦",
  hint: "⌖",
  "no-route": "·",
  won: "✓",
  restarted: "↻",
};

export function GameStatus({ message }: GameStatusProps) {
  const content = STATUS_COPY[message];
  return (
    <section className={`status-card status-${message}`} aria-live="polite">
      <span className="status-mark" aria-hidden="true">{STATUS_MARKS[message]}</span>
      <div>
        <p className="status-title">{content.title}</p>
        <p className="status-detail">{content.detail}</p>
      </div>
    </section>
  );
}
