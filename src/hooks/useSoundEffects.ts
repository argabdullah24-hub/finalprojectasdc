import { useCallback, useRef } from "react";

function playTone(
  context: AudioContext,
  frequency: number,
  startAt: number,
  duration: number,
  volume: number,
  type: OscillatorType,
): void {
  const oscillator = context.createOscillator();
  const gain = context.createGain();
  oscillator.type = type;
  oscillator.frequency.setValueAtTime(frequency, startAt);
  gain.gain.setValueAtTime(0.0001, startAt);
  gain.gain.exponentialRampToValueAtTime(volume, startAt + 0.012);
  gain.gain.exponentialRampToValueAtTime(0.0001, startAt + duration);
  oscillator.connect(gain);
  gain.connect(context.destination);
  oscillator.start(startAt);
  oscillator.stop(startAt + duration + 0.02);
}

export function useSoundEffects(enabled: boolean) {
  const contextRef = useRef<AudioContext | null>(null);

  const getContext = useCallback((): AudioContext | null => {
    if (!enabled) return null;
    if (typeof window === "undefined" || !("AudioContext" in window)) return null;

    if (!contextRef.current) contextRef.current = new AudioContext();
    const context = contextRef.current;
    if (context.state === "suspended") void context.resume();
    return context;
  }, [enabled]);

  const playStep = useCallback(() => {
    const context = getContext();
    if (!context) return;
    const now = context.currentTime;
    playTone(context, 587.33, now, 0.1, 0.055, "triangle");
    playTone(context, 880, now + 0.045, 0.12, 0.035, "sine");
  }, [getContext]);

  const playBlocked = useCallback(() => {
    const context = getContext();
    if (!context) return;
    const now = context.currentTime;
    const oscillator = context.createOscillator();
    const gain = context.createGain();
    oscillator.type = "sine";
    oscillator.frequency.setValueAtTime(196, now);
    oscillator.frequency.exponentialRampToValueAtTime(130, now + 0.16);
    gain.gain.setValueAtTime(0.0001, now);
    gain.gain.exponentialRampToValueAtTime(0.07, now + 0.015);
    gain.gain.exponentialRampToValueAtTime(0.0001, now + 0.18);
    oscillator.connect(gain);
    gain.connect(context.destination);
    oscillator.start(now);
    oscillator.stop(now + 0.2);
  }, [getContext]);

  const playVictory = useCallback(() => {
    const context = getContext();
    if (!context) return;
    const now = context.currentTime;
    [523.25, 659.25, 783.99, 1046.5].forEach((frequency, index) => {
      playTone(context, frequency, now + index * 0.075, 0.28, 0.045, "sine");
    });
  }, [getContext]);

  const playRestart = useCallback(() => {
    const context = getContext();
    if (!context) return;
    const now = context.currentTime;
    playTone(context, 783.99, now, 0.13, 0.04, "sine");
    playTone(context, 523.25, now + 0.08, 0.15, 0.04, "sine");
  }, [getContext]);

  return { playStep, playBlocked, playVictory, playRestart };
}
