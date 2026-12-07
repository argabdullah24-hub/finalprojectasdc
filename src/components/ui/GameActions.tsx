interface GameActionsProps {
  readonly disabled: boolean;
  readonly onHint: () => void;
  readonly onRestart: () => void;
}

export function GameActions({ disabled, onHint, onRestart }: GameActionsProps) {
  return (
    <section className="actions-row" aria-label="Game actions">
      <button className="action-button hint-button" type="button" onClick={onHint} disabled={disabled}>
        <span className="action-icon" aria-hidden="true">✳</span>
        <span>Hint</span>
      </button>
      <button className="action-button restart-button" type="button" onClick={onRestart}>
        <span className="action-icon restart-icon" aria-hidden="true">↺</span>
        <span>Restart</span>
      </button>
    </section>
  );
}
