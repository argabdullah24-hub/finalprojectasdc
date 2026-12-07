interface GameStatsProps {
  readonly moves: number;
  readonly elapsedSeconds: number;
}

function formatTime(seconds: number): string {
  const minutes = Math.floor(seconds / 60);
  const remainder = seconds % 60;
  return `${minutes}:${remainder.toString().padStart(2, "0")}`;
}

export function GameStats({ moves, elapsedSeconds }: GameStatsProps) {
  return (
    <section className="stats-card" aria-label="Game statistics">
      <div className="stats-grid">
        <div className="stat-item">
          <span className="stat-value">{moves.toString().padStart(2, "0")}</span>
          <span className="stat-label">Moves</span>
        </div>
        <div className="stat-item">
          <span className="stat-value">{formatTime(elapsedSeconds)}</span>
          <span className="stat-label">Time</span>
        </div>
      </div>
    </section>
  );
}
