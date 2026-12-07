# Maze Escape

A React, TypeScript, Vite, and React Three Fiber maze game. The 3D maze is
rendered from a fixed orthographic camera directly overhead. Its traveler uses
the animated GLB character in `model/source/model.glb`.

## Run locally

```sh
npm install
npm run dev
```

Use the arrow keys or **W, A, S, D** to move one cell at a time. Movement
buttons are also available for touch screens. Use the sidebar hint and restart
buttons, or press **R** to restart. The header sound switch controls the
generated sound effects for steps, blocked moves, and reaching the exit.

Run `npm run build` to type-check and create the production build.

The original Java assignment remains in `ES234317-DSA-26-FinalProject/`.
