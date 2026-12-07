interface HeaderProps {
  readonly soundEnabled: boolean;
  readonly onToggleSound: () => void;
}

export function Header({ soundEnabled, onToggleSound }: HeaderProps) {
  return (
    <header className="app-header">
      <button
        className={`sound-toggle ${soundEnabled ? "is-on" : ""}`}
        type="button"
        onClick={onToggleSound}
        aria-label={soundEnabled ? "Turn sound off" : "Turn sound on"}
        aria-pressed={soundEnabled}
      >
        <svg viewBox="0 0 24 24" aria-hidden="true">
          <path d="M4 10v4h4l5 4V6l-5 4H4Z" />
          {soundEnabled ? (
            <>
              <path d="M16 9a4 4 0 0 1 0 6" />
              <path d="M18.5 6.5a8 8 0 0 1 0 11" />
            </>
          ) : (
            <>
              <path d="m16 9 5 6" />
              <path d="m21 9-5 6" />
            </>
          )}
        </svg>
        <span>Sound {soundEnabled ? "On" : "Off"}</span>
      </button>
    </header>
  );
}
