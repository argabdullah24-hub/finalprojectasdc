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
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

import maze.MazeBoardPanel.Direction;

public final class MazeApp extends JPanel {
    static final Maze DEMO = new Maze("S..#...", ".#.#.#.", "...#.#.", ".#...#E", ".......");

    private enum StatusKind {
        READY("✳", "Ready", "Find the exit."),
        EXPLORING("✦", "Moving", "Keep going."),
        INVALID("↗", "Blocked", "That tile is a wall."),
        HINT("⌖", "Hint", "Follow the highlighted tile."),
        NO_ROUTE("·", "No route", "Restart the maze."),
        WON("✓", "Exit reached", "Maze complete."),
        RESTARTED("↻", "Restarted", "Back at the start.");

        final String glyph;
        final String title;
        final String detail;

        StatusKind(String glyph, String title, String detail) {
            this.glyph = glyph;
            this.title = title;
            this.detail = detail;
        }
    }

    private static final Color ROOT_BG = new Color(0x09, 0x0F, 0x12);
    private static final Color HEADER_BG = new Color(10, 16, 19, 215);
    private static final Color GOLD_TEXT = new Color(0xD5, 0xBD, 0x80);
    private static final Color MUTED_TEXT = new Color(0x78, 0x84, 0x7E);
    private static final Color BRIGHT_TEXT = new Color(0xE5, 0xDF, 0xCD);

    private final GameState game;
    private final SoundEffects sound = new SoundEffects();
    private final MazeBoardPanel board;

    private final JLabel movesValueLabel = new JLabel("00");
    private final JLabel timeValueLabel = new JLabel("0:00");
    private final StatusCard statusCard = new StatusCard();
    private final SoundToggleButton soundToggleButton = new SoundToggleButton();
    private final PadButton upButton = new PadButton("↑");
    private final PadButton leftButton = new PadButton("←");
    private final PadButton downButton = new PadButton("↓");
    private final PadButton rightButton = new PadButton("→");
    private final ActionButton hintButton = new ActionButton("✳", "Hint", true);
    private final ActionButton restartButton = new ActionButton("↺", "Restart", false);

    private final Timer clockTimer;

    private Cell hint;
    private boolean hintActive;
    private boolean animating;
    private Direction facing = Direction.UP;
    private long startedAtNanos = -1L;
    private int elapsedSeconds;

    public MazeApp(GameState game) {
        super(new BorderLayout());
        this.game = game;
        this.board = new MazeBoardPanel(game, this::finishAnimation);
        this.clockTimer = new Timer(250, e -> updateTimerDisplay());

        setOpaque(true);
        setBackground(ROOT_BG);

        add(buildHeader(), BorderLayout.NORTH);
        add(buildMainShell(), BorderLayout.CENTER);

        wireControls();
        refreshUi(StatusKind.READY, false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        int w = getWidth();
        int h = getHeight();
        g2.setColor(ROOT_BG);
        g2.fillRect(0, 0, w, h);

        g2.setPaint(new RadialGradientPaint(
                new Point2D.Float(w * 0.68f, h * 0.30f),
                Math.max(w, h) * 0.45f,
                new float[]{0f, 1f},
                new Color[]{new Color(35, 63, 53, 52), new Color(9, 15, 18, 0)}));
        g2.fillRect(0, 0, w, h);

        g2.setPaint(new RadialGradientPaint(
                new Point2D.Float(w * 0.07f, h * 0.90f),
                Math.max(w, h) * 0.40f,
                new float[]{0f, 1f},
                new Color[]{new Color(130, 102, 55, 24), new Color(9, 15, 18, 0)}));
        g2.fillRect(0, 0, w, h);
        g2.dispose();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 14)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(HEADER_BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(198, 180, 130, 30));
                g2.drawLine(0, getHeight() - 1, getWidth(), getHeight() - 1);
                g2.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 24, 0, 36));
        soundToggleButton.addActionListener(e -> {
            sound.setEnabled(!sound.isEnabled());
            soundToggleButton.setSoundOn(sound.isEnabled());
        });
        header.add(soundToggleButton);
        return header;
    }

    private JPanel buildMainShell() {
        JPanel shell = new JPanel(new BorderLayout(24, 0));
        shell.setOpaque(false);
        shell.setBorder(new EmptyBorder(24, 36, 28, 36));
        shell.add(board, BorderLayout.CENTER);

        JPanel sidebarHost = new JPanel(new GridBagLayout());
        sidebarHost.setOpaque(false);
        sidebarHost.setPreferredSize(new Dimension(320, 0));

        JPanel sidebar = new JPanel();
        sidebar.setOpaque(false);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(320, 440));

        sidebar.add(buildStatsCard());
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(buildMovementCard());
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(buildActionsRow());
        sidebar.add(Box.createVerticalStrut(12));
        sidebar.add(statusCard);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        sidebarHost.add(sidebar, gbc);

        shell.add(sidebarHost, BorderLayout.EAST);
        return shell;
    }

    private JPanel buildStatsCard() {
        GlassCard card = new GlassCard(14);
        card.setLayout(new GridLayout(1, 2, 0, 0));
        card.setBorder(new EmptyBorder(15, 16, 15, 16));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 82));

        JPanel movesCol = createStatColumn(movesValueLabel, "Moves", false);
        JPanel timeCol = createStatColumn(timeValueLabel, "Time", true);
        card.add(movesCol);
        card.add(timeCol);
        return card;
    }

    private static JPanel createStatColumn(JLabel valueLabel, String caption, boolean leftDivider) {
        JPanel col = new JPanel();
        col.setOpaque(false);
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        if (leftDivider) {
            col.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(194, 177, 139, 32)),
                    new EmptyBorder(0, 14, 0, 0)));
        }
        valueLabel.setFont(new Font("Cambria", Font.PLAIN, 25));
        valueLabel.setForeground(BRIGHT_TEXT);

        JLabel label = new JLabel(caption);
        label.setFont(new Font("SansSerif", Font.PLAIN, 11));
        label.setForeground(MUTED_TEXT);

        col.add(valueLabel);
        col.add(Box.createVerticalStrut(3));
        col.add(label);
        return col;
    }

    private JPanel buildMovementCard() {
        GlassCard card = new GlassCard(14);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(14, 14, 14, 14));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 166));

        JPanel pad = new JPanel(new GridBagLayout());
        pad.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);

        gbc.gridx = 1;
        gbc.gridy = 0;
        pad.add(upButton, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        pad.add(leftButton, gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        pad.add(downButton, gbc);

        gbc.gridx = 2;
        gbc.gridy = 1;
        pad.add(rightButton, gbc);

        card.add(pad);
        return card;
    }

    private JPanel buildActionsRow() {
        JPanel row = new JPanel(new GridLayout(1, 2, 10, 0));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        row.add(hintButton);
        row.add(restartButton);
        return row;
    }

    private void wireControls() {
        bindMove(upButton, Direction.UP, "UP", "W");
        bindMove(downButton, Direction.DOWN, "DOWN", "S");
        bindMove(leftButton, Direction.LEFT, "LEFT", "A");
        bindMove(rightButton, Direction.RIGHT, "RIGHT", "D");

        Action hintAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                showHint();
            }
        };
        hintButton.addActionListener(hintAction);
        bindKey("H", "action-hint", hintAction);

        Action restartAction = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                restart();
            }
        };
        restartButton.addActionListener(restartAction);
        bindKey("R", "action-restart", restartAction);
    }

    private void bindMove(PadButton button, Direction dir, String arrowKey, String wasdKey) {
        Action action = new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                attemptMove(dir);
            }
        };
        button.addActionListener(action);
        bindKey(arrowKey, "move-" + arrowKey, action);
        bindKey(wasdKey, "move-" + wasdKey, action);
    }

    private void bindKey(String keyStroke, String id, Action action) {
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(keyStroke), id);
        getActionMap().put(id, action);
    }

    private void attemptMove(Direction direction) {
        if (game.won() || animating) {
            return;
        }
        facing = direction;
        boolean firstMove = game.moves() == 0;
        boolean moved = game.move(direction.dr, direction.dc);
        if (!moved) {
            sound.playBlocked();
            board.triggerCollision(direction);
            refreshUi(StatusKind.INVALID, false);
            return;
        }

        if (firstMove) {
            startedAtNanos = System.nanoTime();
            clockTimer.start();
        }

        animating = true;
        sound.playStep();

        if (game.won()) {
            clockTimer.stop();
            updateTimerDisplay();
            hint = null;
            hintActive = false;
            sound.playVictory();
            refreshUi(StatusKind.WON, true);
            return;
        }

        if (hintActive) {
            computeHint();
            refreshUi(hint != null ? StatusKind.HINT : StatusKind.NO_ROUTE, true);
        } else {
            refreshUi(StatusKind.EXPLORING, true);
        }
    }

    private void showHint() {
        if (game.won()) {
            hint = null;
            hintActive = false;
            refreshUi(StatusKind.WON, false);
            return;
        }
        hintActive = true;
        try {
            computeHint();
            refreshUi(hint != null ? StatusKind.HINT : StatusKind.NO_ROUTE, false);
        } catch (UnsupportedOperationException unfinished) {
            statusCard.setCustom("Unfinished", unfinished.getMessage(), StatusKind.NO_ROUTE);
        }
    }

    private void computeHint() {
        List<Cell> route = game.route();
        hint = route.size() > 1 ? route.get(1) : null;
    }

    private void restart() {
        clockTimer.stop();
        game.reset();
        hint = null;
        hintActive = false;
        animating = false;
        facing = Direction.UP;
        startedAtNanos = -1L;
        elapsedSeconds = 0;
        sound.playRestart();
        refreshUi(StatusKind.RESTARTED, false);
    }

    private void finishAnimation() {
        animating = false;
        updateActionStates();
    }

    private void updateTimerDisplay() {
        if (startedAtNanos > 0) {
            elapsedSeconds = (int) ((System.nanoTime() - startedAtNanos) / 1_000_000_000L);
            timeValueLabel.setText(MazeBoardPanel.formatTime(elapsedSeconds));
            board.setDisplayedSeconds(elapsedSeconds);
        }
    }

    private void refreshUi(StatusKind status, boolean animateMove) {
        movesValueLabel.setText(String.format("%02d", game.moves()));
        timeValueLabel.setText(MazeBoardPanel.formatTime(elapsedSeconds));
        statusCard.setStatus(status);
        updateActionStates();
        board.syncState(game.player(), hint, facing, animateMove, elapsedSeconds);
    }

    private void updateActionStates() {
        boolean moveDisabled = game.won() || animating;
        upButton.setEnabled(!moveDisabled);
        downButton.setEnabled(!moveDisabled);
        leftButton.setEnabled(!moveDisabled);
        rightButton.setEnabled(!moveDisabled);
        hintButton.setEnabled(!game.won());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Maze Escape | ES234317");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setMinimumSize(new Dimension(920, 620));
            frame.setContentPane(new MazeApp(new GameState(DEMO, new BfsFinder())));
            frame.setSize(1120, 720);
            frame.setLocationByPlatform(true);
            frame.setVisible(true);
        });
    }

    private static class GlassCard extends JPanel {
        private final int arc;

        GlassCard(int arc) {
            this.arc = arc;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D shape = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, arc, arc);
            g2.setPaint(new GradientPaint(
                    0, 0, new Color(24, 34, 36, 242),
                    getWidth(), getHeight(), new Color(15, 23, 26, 242)));
            g2.fill(shape);
            g2.setColor(new Color(195, 175, 126, 36));
            g2.draw(shape);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class PadButton extends JButton {
        PadButton(String symbol) {
            super(symbol);
            setPreferredSize(new Dimension(54, 54));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setFont(new Font("SansSerif", Font.PLAIN, 22));
            setForeground(new Color(0xC8, 0xB8, 0x7F));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            getModel().addChangeListener(e -> repaint());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean enabled = isEnabled();
            boolean hover = enabled && getModel().isRollover();
            boolean pressed = enabled && getModel().isPressed();

            int w = getWidth();
            int h = getHeight();
            double yOffset = pressed ? 1.0 : (hover ? -1.0 : 0.0);
            RoundRectangle2D rect = new RoundRectangle2D.Double(1, 1 + yOffset, w - 2, h - 3, 13, 13);

            Color top = hover ? new Color(0x34, 0x41, 0x3D) : new Color(0x27, 0x32, 0x35);
            Color bot = hover ? new Color(0x20, 0x2C, 0x2B) : new Color(0x1A, 0x24, 0x27);
            if (!enabled) {
                top = new Color(39, 50, 53, 110);
                bot = new Color(26, 36, 39, 110);
            }
            g2.setPaint(new GradientPaint(0, 0, top, w, h, bot));
            g2.fill(rect);

            g2.setColor(hover
                    ? new Color(213, 185, 116, 170)
                    : new Color(194, 177, 139, enabled ? 56 : 25));
            g2.draw(rect);

            setForeground(enabled
                    ? (hover ? new Color(0xF0, 0xD2, 0x83) : new Color(0xC8, 0xB8, 0x7F))
                    : new Color(200, 184, 127, 90));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class ActionButton extends JButton {
        private final boolean goldVariant;

        ActionButton(String iconText, String label, boolean goldVariant) {
            super(iconText + "  " + label);
            this.goldVariant = goldVariant;
            setPreferredSize(new Dimension(140, 44));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setFont(new Font("SansSerif", Font.BOLD, 12));
            setForeground(goldVariant ? GOLD_TEXT : new Color(0xB8, 0xB8, 0xA6));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            getModel().addChangeListener(e -> repaint());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean enabled = isEnabled();
            boolean hover = enabled && getModel().isRollover();

            RoundRectangle2D rect = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 10, 10);
            if (goldVariant) {
                g2.setPaint(new GradientPaint(
                        0, 0, hover ? new Color(125, 100, 56, 95) : new Color(109, 87, 47, 72),
                        getWidth(), getHeight(), new Color(34, 40, 34, 150)));
            } else {
                g2.setColor(hover ? new Color(0x20, 0x2C, 0x2D) : new Color(25, 35, 37, 230));
            }
            g2.fill(rect);

            Color borderColor = hover
                    ? new Color(213, 185, 116, 155)
                    : (goldVariant ? new Color(197, 167, 99, 95) : new Color(198, 178, 126, 52));
            if (!enabled) {
                borderColor = new Color(197, 167, 99, 40);
            }
            g2.setColor(borderColor);
            g2.draw(rect);

            if (goldVariant) {
                setForeground(enabled ? GOLD_TEXT : new Color(213, 189, 128, 95));
            } else {
                setForeground(enabled ? new Color(0xB8, 0xB8, 0xA6) : new Color(184, 184, 166, 95));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class SoundToggleButton extends JButton {
        private boolean soundOn = true;

        SoundToggleButton() {
            super("Sound On");
            setPreferredSize(new Dimension(112, 36));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setHorizontalAlignment(SwingConstants.RIGHT);
            setBorder(new EmptyBorder(0, 30, 0, 12));
            setFont(new Font("SansSerif", Font.PLAIN, 11));
            setForeground(new Color(0xD0, 0xB7, 0x79));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            getModel().addChangeListener(e -> repaint());
        }

        void setSoundOn(boolean soundOn) {
            this.soundOn = soundOn;
            setText(soundOn ? "Sound On" : "Sound Off");
            setForeground(soundOn ? new Color(0xD0, 0xB7, 0x79) : new Color(0x8D, 0x97, 0x8F));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean hover = getModel().isRollover();

            RoundRectangle2D rect = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.setColor(hover ? new Color(198, 171, 106, 22) : new Color(255, 255, 255, 8));
            g2.fill(rect);
            g2.setColor(hover
                    ? new Color(213, 186, 120, 160)
                    : (soundOn ? new Color(198, 171, 106, 105) : new Color(184, 166, 123, 60)));
            g2.draw(rect);

            // Speaker icon
            g2.setColor(getForeground());
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int sx = 12;
            int sy = getHeight() / 2;
            Path2D speaker = new Path2D.Double();
            speaker.moveTo(sx, sy - 3);
            speaker.lineTo(sx + 3, sy - 3);
            speaker.lineTo(sx + 7, sy - 6);
            speaker.lineTo(sx + 7, sy + 6);
            speaker.lineTo(sx + 3, sy + 3);
            speaker.lineTo(sx, sy + 3);
            speaker.closePath();
            g2.draw(speaker);

            if (soundOn) {
                g2.draw(new Arc2D.Double(sx + 7, sy - 4, 5, 8, -55, 110, Arc2D.OPEN));
                g2.draw(new Arc2D.Double(sx + 8, sy - 7, 8, 14, -55, 110, Arc2D.OPEN));
            } else {
                g2.drawLine(sx + 10, sy - 3, sx + 15, sy + 3);
                g2.drawLine(sx + 15, sy - 3, sx + 10, sy + 3);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final class StatusCard extends JPanel {
        private final JLabel badge = new JLabel("*", SwingConstants.CENTER);
        private final JLabel title = new JLabel("Ready");
        private final JLabel detail = new JLabel("Find the exit.");
        private StatusKind kind = StatusKind.READY;

        StatusCard() {
            setOpaque(false);
            setLayout(new BorderLayout(10, 0));
            setBorder(new EmptyBorder(10, 12, 10, 12));
            setPreferredSize(new Dimension(320, 60));
            setMinimumSize(new Dimension(320, 60));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

            badge.setPreferredSize(new Dimension(28, 28));
            badge.setFont(new Font("SansSerif", Font.BOLD, 14));

            JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 2));
            textPanel.setOpaque(false);

            title.setFont(new Font("SansSerif", Font.BOLD, 12));
            title.setForeground(new Color(0xD5, 0xD4, 0xC5));
            detail.setFont(new Font("SansSerif", Font.PLAIN, 11));
            detail.setForeground(new Color(0x87, 0x90, 0x87));

            textPanel.add(title);
            textPanel.add(detail);

            add(badge, BorderLayout.WEST);
            add(textPanel, BorderLayout.CENTER);
        }

        void setStatus(StatusKind kind) {
            setCustom(kind.title, kind.detail, kind);
        }

        void setCustom(String titleText, String detailText, StatusKind kind) {
            this.kind = kind;
            badge.setText(kind.glyph);
            title.setText(titleText);
            detail.setText(detailText);
            badge.setForeground(badgeColor());
            validate();
            repaint();
        }

        private Color badgeColor() {
            return switch (kind) {
                case INVALID, NO_ROUTE -> new Color(0xD1, 0xA1, 0x7F);
                case HINT, WON -> new Color(0xDD, 0xC4, 0x7E);
                default -> new Color(0xC3, 0xBD, 0x89);
            };
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            RoundRectangle2D card = new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1, getHeight() - 1, 10, 10);

            Color bg;
            Color border;
            switch (kind) {
                case INVALID, NO_ROUTE -> {
                    bg = new Color(53, 36, 29, 150);
                    border = new Color(170, 120, 88, 60);
                }
                case HINT, WON -> {
                    bg = new Color(62, 51, 31, 130);
                    border = new Color(202, 172, 105, 70);
                }
                default -> {
                    bg = new Color(28, 40, 37, 175);
                    border = new Color(145, 165, 133, 45);
                }
            }
            g2.setColor(bg);
            g2.fill(card);
            g2.setColor(border);
            g2.draw(card);

            RoundRectangle2D badgeBox = new RoundRectangle2D.Double(12, (getHeight() - 28) / 2.0, 28, 28, 7, 7);
            g2.setColor(new Color(143, 162, 120, 32));
            g2.fill(badgeBox);
            g2.setColor(new Color(178, 186, 137, 50));
            g2.draw(badgeBox);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
