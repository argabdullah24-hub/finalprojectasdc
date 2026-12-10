/* 
ES234317-Algorithm and Data Structures
Semester Ganjil, 2024/2025
Group Capstone Project
Group #1
1 - 5026251172 - Irwan Maulana 1
2 - 5026251147 - Aryansyah Achmad Fathi Robbani 2
3 - 5026251189 - Arga Abdullah Firdhany 3
*/

package maze;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Polygon;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Pure-Java 2.5D top-down maze renderer matching the dark emerald & gold aesthetic,
 * smooth player movement, collision recoil, pulsing hint ring, and victory overlay.
 */
final class MazeBoardPanel extends JPanel {
    enum Direction {
        UP(-1, 0, -Math.PI / 2.0),
        DOWN(1, 0, Math.PI / 2.0),
        LEFT(0, -1, Math.PI),
        RIGHT(0, 1, 0.0);

        final int dr;
        final int dc;
        final double angleRad;

        Direction(int dr, int dc, double angleRad) {
            this.dr = dr;
            this.dc = dc;
            this.angleRad = angleRad;
        }
    }

    private static final Color CANVAS_BG = new Color(0x0C, 0x12, 0x15);
    private static final Color CANVAS_BORDER = new Color(202, 182, 132, 46);
    private static final Color PLINTH_COLOR = new Color(0x10, 0x19, 0x1C);
    private static final Color TILE_START = new Color(0x21, 0x4B, 0x3C);
    private static final Color TILE_EXIT = new Color(0x56, 0x3F, 0x1B);
    private static final Color TILE_WALL_BASE = new Color(0x16, 0x20, 0x23);
    private static final Color TILE_EVEN = new Color(0x1C, 0x27, 0x2A);
    private static final Color TILE_ODD = new Color(0x21, 0x2D, 0x30);

    private static final Color WALL_SIDE = new Color(0x14, 0x1D, 0x20);
    private static final Color WALL_TOP = new Color(0x34, 0x47, 0x4C);
    private static final Color WALL_TOP_BOTTOM = new Color(0x26, 0x35, 0x38);
    private static final Color WALL_TOP_HIGHLIGHT = new Color(215, 228, 224, 52);
    private static final Color WALL_SHADOW = new Color(0, 0, 0, 105);

    private static final Color EXIT_BASE = new Color(0xB5, 0x8A, 0x43);
    private static final Color EXIT_RING = new Color(0xF2, 0xD5, 0x94);
    private static final Color EXIT_GEM = new Color(0xF0, 0xCD, 0x7A);
    private static final Color HINT_RING = new Color(0xE4, 0xBD, 0x70, 235);

    private final GameState game;
    private final Runnable onAnimationComplete;

    private Cell hintCell;
    private boolean animating;
    private Direction facing = Direction.UP;
    private Direction collisionDirection = Direction.UP;
    private long collisionStartNanos = -1L;

    private double renderCol;
    private double renderRow;
    private double renderAngle;
    private boolean notifiedCurrentTarget = true;

    private long lastTickNanos;
    private double elapsedTimeSeconds;
    private int displayedSeconds;

    MazeBoardPanel(GameState game, Runnable onAnimationComplete) {
        this.game = game;
        this.onAnimationComplete = onAnimationComplete;
        this.renderCol = game.player().col();
        this.renderRow = game.player().row();
        this.renderAngle = facing.angleRad;
        this.lastTickNanos = System.nanoTime();

        setOpaque(false);
        setPreferredSize(new Dimension(680, 520));

        Timer frameTimer = new Timer(16, e -> tick());
        frameTimer.start();
    }

    void syncState(Cell player, Cell hintCell, Direction facing, boolean animateMove, int elapsedSeconds) {
        this.hintCell = hintCell;
        this.facing = facing;
        this.displayedSeconds = elapsedSeconds;
        if (!animateMove) {
            this.renderCol = player.col();
            this.renderRow = player.row();
            this.animating = false;
            this.notifiedCurrentTarget = true;
        } else {
            this.animating = true;
            this.notifiedCurrentTarget = false;
        }
        repaint();
    }

    void triggerCollision(Direction direction) {
        this.facing = direction;
        this.collisionDirection = direction;
        this.collisionStartNanos = System.nanoTime();
        repaint();
    }

    void setDisplayedSeconds(int elapsedSeconds) {
        this.displayedSeconds = elapsedSeconds;
        if (game.won()) {
            repaint();
        }
    }

    private void tick() {
        long now = System.nanoTime();
        double delta = Math.min(0.05, Math.max(0.001, (now - lastTickNanos) / 1_000_000_000.0));
        lastTickNanos = now;
        elapsedTimeSeconds += delta;

        Cell target = game.player();
        double targetCol = target.col();
        double targetRow = target.row();

        if (animating) {
            double blend = 1.0 - Math.exp(-delta * 14.0);
            renderCol += (targetCol - renderCol) * blend;
            renderRow += (targetRow - renderRow) * blend;

            double distance = Math.hypot(targetCol - renderCol, targetRow - renderRow);
            if (distance < 0.025) {
                renderCol = targetCol;
                renderRow = targetRow;
                animating = false;
                if (!notifiedCurrentTarget) {
                    notifiedCurrentTarget = true;
                    onAnimationComplete.run();
                }
            }
        } else {
            renderCol = targetCol;
            renderRow = targetRow;
        }

        double angleDelta = Math.atan2(
                Math.sin(facing.angleRad - renderAngle),
                Math.cos(facing.angleRad - renderAngle));
        renderAngle += angleDelta * (1.0 - Math.exp(-delta * 14.0));

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        double arc = 18.0;

        Shape outerClip = new RoundRectangle2D.Double(1, 1, w - 2, h - 2, arc, arc);
        g2.setColor(CANVAS_BG);
        g2.fill(outerClip);

        Shape prevClip = g2.getClip();
        g2.clip(outerClip);

        paintAmbientLights(g2, w, h);

        double shakeX = 0;
        double shakeY = 0;
        if (collisionStartNanos > 0) {
            double colElapsed = (System.nanoTime() - collisionStartNanos) / 1_000_000_000.0;
            if (colElapsed < 0.28) {
                double decay = Math.exp(-colElapsed * 10.0);
                shakeX = Math.sin(colElapsed * 55.0) * 3.5 * decay;
                shakeY = Math.cos(colElapsed * 47.0) * 1.5 * decay;
            }
        }

        Maze maze = game.maze();
        int cols = maze.width();
        int rows = maze.height();

        double pad = 42.0;
        double tileSize = Math.min((w - pad * 2) / (cols + 0.6), (h - pad * 2) / (rows + 0.6));
        tileSize = Math.max(28.0, tileSize);

        double boardW = cols * tileSize;
        double boardH = rows * tileSize;
        double originX = (w - boardW) / 2.0 + shakeX;
        double originY = (h - boardH) / 2.0 + shakeY;

        paintPlinth(g2, originX, originY, boardW, boardH, tileSize);
        paintFloorTiles(g2, maze, originX, originY, tileSize);
        paintWallShadows(g2, maze, originX, originY, tileSize);
        paintExitMarker(g2, maze.exit(), originX, originY, tileSize);
        if (hintCell != null) {
            paintHintMarker(g2, hintCell, originX, originY, tileSize);
        }
        paintWalls(g2, maze, originX, originY, tileSize);
        paintPlayer(g2, originX, originY, tileSize);

        if (game.won()) {
            paintVictoryOverlay(g2, w, h);
        }

        g2.setClip(prevClip);
        g2.setColor(CANVAS_BORDER);
        g2.setStroke(new BasicStroke(1.2f));
        g2.draw(outerClip);
        g2.dispose();
    }

    private void paintAmbientLights(Graphics2D g2, int w, int h) {
        RadialGradientPaint emeraldGlow = new RadialGradientPaint(
                new Point2D.Float(w * 0.68f, h * 0.30f),
                Math.max(w, h) * 0.55f,
                new float[]{0f, 1f},
                new Color[]{new Color(45, 88, 72, 70), new Color(12, 18, 21, 0)});
        g2.setPaint(emeraldGlow);
        g2.fillRect(0, 0, w, h);

        RadialGradientPaint warmGlow = new RadialGradientPaint(
                new Point2D.Float(w * 0.25f, h * 0.22f),
                Math.max(w, h) * 0.50f,
                new float[]{0f, 1f},
                new Color[]{new Color(220, 180, 110, 26), new Color(12, 18, 21, 0)});
        g2.setPaint(warmGlow);
        g2.fillRect(0, 0, w, h);
    }

    private void paintPlinth(
            Graphics2D g2, double originX, double originY, double boardW, double boardH, double tileSize) {
        double margin = tileSize * 0.28;
        double depth = tileSize * 0.14;
        RoundRectangle2D shadow = new RoundRectangle2D.Double(
                originX - margin + 6,
                originY - margin + depth + 8,
                boardW + margin * 2,
                boardH + margin * 2,
                16,
                16);
        g2.setColor(new Color(0, 0, 0, 110));
        g2.fill(shadow);

        RoundRectangle2D plinth = new RoundRectangle2D.Double(
                originX - margin,
                originY - margin,
                boardW + margin * 2,
                boardH + margin * 2 + depth * 0.5,
                14,
                14);
        g2.setColor(PLINTH_COLOR);
        g2.fill(plinth);

        g2.setColor(new Color(255, 255, 255, 16));
        g2.setStroke(new BasicStroke(1f));
        g2.draw(plinth);
    }

    private void paintFloorTiles(
            Graphics2D g2, Maze maze, double originX, double originY, double tileSize) {
        double gap = Math.max(1.5, tileSize * 0.04);
        double size = tileSize - gap;
        double radius = Math.max(4.0, tileSize * 0.09);

        for (int r = 0; r < maze.height(); r++) {
            for (int c = 0; c < maze.width(); c++) {
                Cell cell = new Cell(r, c);
                double x = originX + c * tileSize + gap / 2.0;
                double y = originY + r * tileSize + gap / 2.0;

                Color fill;
                if (cell.equals(maze.start())) {
                    fill = TILE_START;
                } else if (cell.equals(maze.exit())) {
                    fill = TILE_EXIT;
                } else if (!maze.open(cell)) {
                    fill = TILE_WALL_BASE;
                } else {
                    fill = ((r + c) % 2 == 0) ? TILE_EVEN : TILE_ODD;
                }

                RoundRectangle2D tile = new RoundRectangle2D.Double(x, y, size, size, radius, radius);
                g2.setColor(fill);
                g2.fill(tile);

                g2.setColor(new Color(255, 255, 255, cell.equals(maze.start()) || cell.equals(maze.exit()) ? 34 : 14));
                g2.setStroke(new BasicStroke(1f));
                g2.draw(tile);
            }
        }
    }

    private void paintWallShadows(
            Graphics2D g2, Maze maze, double originX, double originY, double tileSize) {
        double offset = tileSize * 0.14;
        double gap = Math.max(2.0, tileSize * 0.05);
        double size = tileSize - gap;
        double radius = Math.max(4.0, tileSize * 0.10);

        g2.setColor(WALL_SHADOW);
        for (int r = 0; r < maze.height(); r++) {
            for (int c = 0; c < maze.width(); c++) {
                if (!maze.open(new Cell(r, c))) {
                    double x = originX + c * tileSize + gap / 2.0 + offset;
                    double y = originY + r * tileSize + gap / 2.0 + offset * 1.15;
                    g2.fill(new RoundRectangle2D.Double(x, y, size, size, radius, radius));
                }
            }
        }
    }

    private void paintWalls(
            Graphics2D g2, Maze maze, double originX, double originY, double tileSize) {
        double gap = Math.max(2.0, tileSize * 0.06);
        double size = tileSize - gap;
        double extrude = tileSize * 0.13;
        double radius = Math.max(4.0, tileSize * 0.10);

        for (int r = 0; r < maze.height(); r++) {
            for (int c = 0; c < maze.width(); c++) {
                if (!maze.open(new Cell(r, c))) {
                    double x = originX + c * tileSize + gap / 2.0;
                    double y = originY + r * tileSize + gap / 2.0;

                    RoundRectangle2D side = new RoundRectangle2D.Double(
                            x, y, size, size, radius, radius);
                    g2.setColor(WALL_SIDE);
                    g2.fill(side);

                    RoundRectangle2D top = new RoundRectangle2D.Double(
                            x, y - extrude * 0.65, size, size - extrude * 0.25, radius, radius);
                    Paint topPaint = new GradientPaint(
                            (float) x, (float) (y - extrude * 0.65), WALL_TOP,
                            (float) (x + size), (float) (y + size), WALL_TOP_BOTTOM);
                    g2.setPaint(topPaint);
                    g2.fill(top);

                    g2.setColor(WALL_TOP_HIGHLIGHT);
                    g2.setStroke(new BasicStroke(1.2f));
                    g2.draw(top);
                }
            }
        }
    }

    private void paintExitMarker(
            Graphics2D g2, Cell exit, double originX, double originY, double tileSize) {
        double cx = originX + (exit.col() + 0.5) * tileSize;
        double cy = originY + (exit.row() + 0.5) * tileSize;

        RadialGradientPaint exitGlow = new RadialGradientPaint(
                new Point2D.Double(cx, cy),
                (float) (tileSize * 0.65),
                new float[]{0f, 1f},
                new Color[]{new Color(240, 205, 122, 65), new Color(240, 205, 122, 0)});
        g2.setPaint(exitGlow);
        g2.fill(new Ellipse2D.Double(cx - tileSize * 0.65, cy - tileSize * 0.65, tileSize * 1.3, tileSize * 1.3));

        double baseR = tileSize * 0.34;
        g2.setColor(new Color(0, 0, 0, 90));
        g2.fill(new Ellipse2D.Double(cx - baseR + 2, cy - baseR + 4, baseR * 2, baseR * 2));

        g2.setColor(EXIT_BASE);
        g2.fill(new Ellipse2D.Double(cx - baseR, cy - baseR, baseR * 2, baseR * 2));

        double ringR = tileSize * 0.255;
        g2.setColor(EXIT_RING);
        g2.setStroke(new BasicStroke((float) Math.max(2.0, tileSize * 0.05)));
        g2.draw(new Ellipse2D.Double(cx - ringR, cy - ringR, ringR * 2, ringR * 2));

        double pulse = 1.0 + Math.sin(elapsedTimeSeconds * 3.0) * 0.08;
        double gemR = tileSize * 0.13 * pulse;
        AffineTransform old = g2.getTransform();
        g2.translate(cx, cy);
        g2.rotate(Math.PI / 4.0 + elapsedTimeSeconds * 0.45);
        g2.setColor(EXIT_GEM);
        g2.fill(new RoundRectangle2D.Double(-gemR, -gemR, gemR * 2, gemR * 2, 3, 3));
        g2.setColor(new Color(255, 248, 220, 180));
        g2.setStroke(new BasicStroke(1.2f));
        g2.draw(new RoundRectangle2D.Double(-gemR, -gemR, gemR * 2, gemR * 2, 3, 3));
        g2.setTransform(old);
    }

    private void paintHintMarker(
            Graphics2D g2, Cell hint, double originX, double originY, double tileSize) {
        double cx = originX + (hint.col() + 0.5) * tileSize;
        double cy = originY + (hint.row() + 0.5) * tileSize;
        double pulse = 1.0 + Math.sin(elapsedTimeSeconds * 4.0) * 0.07;

        double outerR = tileSize * 0.37 * pulse;
        g2.setColor(new Color(0xE4, 0xBD, 0x70, 55));
        g2.fill(new Ellipse2D.Double(cx - outerR, cy - outerR, outerR * 2, outerR * 2));

        g2.setColor(HINT_RING);
        g2.setStroke(new BasicStroke((float) Math.max(2.2, tileSize * 0.06)));
        g2.draw(new Ellipse2D.Double(cx - outerR, cy - outerR, outerR * 2, outerR * 2));
    }

    private void paintPlayer(Graphics2D g2, double originX, double originY, double tileSize) {
        double cx = originX + (renderCol + 0.5) * tileSize;
        double cy = originY + (renderRow + 0.5) * tileSize;

        double recoilOffsetX = 0;
        double recoilOffsetY = 0;
        if (collisionStartNanos > 0) {
            double elapsed = (System.nanoTime() - collisionStartNanos) / 1_000_000_000.0;
            if (elapsed < 0.42) {
                double recoil = Math.sin(Math.min(elapsed / 0.09, 1.0) * Math.PI / 2.0)
                        * Math.exp(-Math.max(0.0, elapsed - 0.09) * 11.0);
                double shake = elapsed < 0.32 ? Math.sin(elapsed * 58.0) * Math.exp(-elapsed * 13.0) : 0.0;
                double dx = collisionDirection.dc;
                double dy = collisionDirection.dr;
                recoilOffsetX = (dx * recoil * 0.14 - dy * shake * 0.03) * tileSize;
                recoilOffsetY = (dy * recoil * 0.14 + dx * shake * 0.03) * tileSize;
            }
        }

        double bob = animating ? Math.abs(Math.sin(elapsedTimeSeconds * 14.0)) * tileSize * 0.05 : 0.0;
        double px = cx + recoilOffsetX;
        double py = cy + recoilOffsetY - bob;

        RadialGradientPaint lanternGlow = new RadialGradientPaint(
                new Point2D.Double(px, py),
                (float) (tileSize * 0.85),
                new float[]{0f, 1f},
                new Color[]{new Color(243, 217, 161, 56), new Color(243, 217, 161, 0)});
        g2.setPaint(lanternGlow);
        g2.fill(new Ellipse2D.Double(px - tileSize * 0.85, py - tileSize * 0.85, tileSize * 1.7, tileSize * 1.7));

        double shadowR = tileSize * 0.28;
        g2.setColor(new Color(0, 0, 0, 95));
        g2.fill(new Ellipse2D.Double(cx - shadowR + 3, cy - shadowR + 5, shadowR * 2, shadowR * 2));

        AffineTransform old = g2.getTransform();
        g2.translate(px, py);
        g2.rotate(renderAngle);

        double stride = animating ? Math.sin(elapsedTimeSeconds * 16.0) * tileSize * 0.07 : 0.0;

        // Boots / stride feet
        double footW = tileSize * 0.13;
        double footH = tileSize * 0.10;
        g2.setColor(new Color(0x1B, 0x24, 0x26));
        g2.fill(new RoundRectangle2D.Double(stride - footW * 0.3, -tileSize * 0.21, footW, footH, 4, 4));
        g2.fill(new RoundRectangle2D.Double(-stride - footW * 0.3, tileSize * 0.11, footW, footH, 4, 4));

        // Explorer cloak / shoulders
        double bodyW = tileSize * 0.42;
        double bodyH = tileSize * 0.48;
        g2.setColor(new Color(0x2D, 0x5A, 0x4C));
        g2.fill(new RoundRectangle2D.Double(-bodyW * 0.52, -bodyH * 0.5, bodyW, bodyH, tileSize * 0.18, tileSize * 0.18));
        g2.setColor(new Color(0x88, 0xB8, 0xA2, 130));
        g2.setStroke(new BasicStroke(1.2f));
        g2.draw(new RoundRectangle2D.Double(-bodyW * 0.52, -bodyH * 0.5, bodyW, bodyH, tileSize * 0.18, tileSize * 0.18));

        // Backpack
        double packW = tileSize * 0.14;
        double packH = tileSize * 0.28;
        g2.setColor(new Color(0x8C, 0x6A, 0x3A));
        g2.fill(new RoundRectangle2D.Double(-bodyW * 0.62, -packH * 0.5, packW, packH, 4, 4));

        // Forward lantern / direction visor
        double headR = tileSize * 0.18;
        g2.setColor(new Color(0xE7, 0xDF, 0xCA));
        g2.fill(new Ellipse2D.Double(-headR * 0.7, -headR, headR * 2, headR * 2));
        g2.setColor(new Color(0x23, 0x30, 0x33));
        g2.setStroke(new BasicStroke(1.4f));
        g2.draw(new Ellipse2D.Double(-headR * 0.7, -headR, headR * 2, headR * 2));

        // Gold directional pointer on front
        Path2D visor = new Path2D.Double();
        visor.moveTo(headR * 1.45, 0);
        visor.lineTo(headR * 0.65, -headR * 0.55);
        visor.lineTo(headR * 0.65, headR * 0.55);
        visor.closePath();
        g2.setColor(new Color(0xF0, 0xCD, 0x7A));
        g2.fill(visor);

        g2.setTransform(old);
    }

    private void paintVictoryOverlay(Graphics2D g2, int w, int h) {
        g2.setColor(new Color(6, 11, 12, 165));
        g2.fillRect(0, 0, w, h);

        double cardW = Math.min(310, w - 40);
        double cardH = 118;
        double cardX = (w - cardW) / 2.0;
        double cardY = (h - cardH) / 2.0;

        g2.setColor(new Color(0, 0, 0, 120));
        g2.fill(new RoundRectangle2D.Double(cardX + 4, cardY + 10, cardW, cardH, 24, 24));

        RoundRectangle2D card = new RoundRectangle2D.Double(cardX, cardY, cardW, cardH, 22, 22);
        g2.setPaint(new GradientPaint(
                (float) cardX, (float) cardY, new Color(0x1F, 0x2A, 0x28),
                (float) (cardX + cardW), (float) (cardY + cardH), new Color(0x0F, 0x16, 0x17)));
        g2.fill(card);

        g2.setColor(new Color(209, 181, 113, 110));
        g2.setStroke(new BasicStroke(1.3f));
        g2.draw(card);

        Font titleFont = new Font("Georgia", Font.PLAIN, 26);
        g2.setFont(titleFont);
        g2.setColor(new Color(0xEE, 0xE8, 0xD8));
        String title = "Maze complete";
        FontMetrics titleMetrics = g2.getFontMetrics();
        int titleX = (int) (cardX + (cardW - titleMetrics.stringWidth(title)) / 2.0);
        int titleY = (int) (cardY + 52);
        g2.drawString(title, titleX, titleY);

        Font statsFont = new Font("SansSerif", Font.PLAIN, 13);
        g2.setFont(statsFont);
        String left = game.moves() + " moves  ";
        String dot = "·";
        String right = "  " + formatTime(displayedSeconds);
        FontMetrics fm = g2.getFontMetrics();
        int totalWidth = fm.stringWidth(left) + fm.stringWidth(dot) + fm.stringWidth(right);
        int startX = (int) (cardX + (cardW - totalWidth) / 2.0);
        int statsY = (int) (cardY + 84);

        g2.setColor(new Color(0xB9, 0xB9, 0xA8));
        g2.drawString(left, startX, statsY);
        g2.setColor(new Color(0xB3, 0x9A, 0x60));
        g2.drawString(dot, startX + fm.stringWidth(left), statsY);
        g2.setColor(new Color(0xB9, 0xB9, 0xA8));
        g2.drawString(right, startX + fm.stringWidth(left) + fm.stringWidth(dot), statsY);
    }

    static String formatTime(int seconds) {
        int minutes = seconds / 60;
        int remainder = seconds % 60;
        return String.format("%d:%02d", minutes, remainder);
    }
}
