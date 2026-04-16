package RoboSimJava;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class Main extends JFrame {

    // Константы игры
    private static final int BOARD_WIDTH = 10;
    private static final int BOARD_HEIGHT = 20;
    private static final int CELL_SIZE = 30;
    private static final int WINDOW_WIDTH = BOARD_WIDTH * CELL_SIZE + 200;
    private static final int WINDOW_HEIGHT = BOARD_HEIGHT * CELL_SIZE + 50;

    // Цвета тетрамино (добавляем дополнительный элемент для нулевого значения)
    private static final Color[] COLORS = {
            Color.BLACK,               // 0 - пустая клетка (черный)
            new Color(0, 240, 240),   // 1 - I - голубой
            new Color(0, 0, 240),     // 2 - J - синий
            new Color(240, 160, 0),   // 3 - L - оранжевый
            new Color(240, 240, 0),   // 4 - O - желтый
            new Color(0, 240, 0),     // 5 - S - зеленый
            new Color(160, 0, 240),   // 6 - T - фиолетовый
            new Color(240, 0, 0)      // 7 - Z - красный
    };

    // Формы тетрамино
    private static final int[][][] SHAPES = {
            // I
            {
                    {0, 0, 0, 0},
                    {1, 1, 1, 1},
                    {0, 0, 0, 0},
                    {0, 0, 0, 0}
            },
            // J
            {
                    {1, 0, 0},
                    {1, 1, 1},
                    {0, 0, 0}
            },
            // L
            {
                    {0, 0, 1},
                    {1, 1, 1},
                    {0, 0, 0}
            },
            // O
            {
                    {1, 1},
                    {1, 1}
            },
            // S
            {
                    {0, 1, 1},
                    {1, 1, 0},
                    {0, 0, 0}
            },
            // T
            {
                    {0, 1, 0},
                    {1, 1, 1},
                    {0, 0, 0}
            },
            // Z
            {
                    {1, 1, 0},
                    {0, 1, 1},
                    {0, 0, 0}
            }
    };

    // Игровое поле
    private int[][] board = new int[BOARD_HEIGHT][BOARD_WIDTH];

    // Текущая фигура
    private int currentPiece;
    private int currentRotation;
    private int currentX;
    private int currentY;
    private Color currentColor;

    // Следующая фигура
    private int nextPiece;
    private Color nextColor;

    // Игровые параметры
    private boolean gameOver = false;
    private boolean isPaused = false;
    private int score = 0;
    private int level = 1;
    private int linesCleared = 0;

    // Таймер и управление
    private Timer gameTimer;
    private final int INITIAL_DELAY = 500;
    private Random random = new Random();

    // Компоненты интерфейса
    private GamePanel gamePanel;
    private JLabel scoreLabel;
    private JLabel levelLabel;
    private JLabel linesLabel;
    private JButton startButton;
    private JButton pauseButton;

    public Main() {
        setTitle("Тетрис");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Инициализация игрового поля
        initBoard();

        // Создание игровой панели
        gamePanel = new GamePanel();
        gamePanel.setPreferredSize(new Dimension(BOARD_WIDTH * CELL_SIZE, BOARD_HEIGHT * CELL_SIZE));

        // Создание панели информации
        JPanel infoPanel = createInfoPanel();

        // Создание панели управления
        JPanel controlPanel = createControlPanel();

        // Сборка интерфейса
        add(gamePanel, BorderLayout.CENTER);
        add(infoPanel, BorderLayout.EAST);
        add(controlPanel, BorderLayout.SOUTH);

        // Настройка клавиш
        setupKeyBindings();

        // Настройка окна
        pack();
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);

        // Генерируем первую следующую фигуру
        nextPiece = random.nextInt(SHAPES.length);
    }

    private void initBoard() {
        for (int i = 0; i < BOARD_HEIGHT; i++) {
            for (int j = 0; j < BOARD_WIDTH; j++) {
                board[i][j] = 0; // 0 означает пустую клетку
            }
        }
    }

    private JPanel createInfoPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        scoreLabel = new JLabel("Счет: 0");
        levelLabel = new JLabel("Уровень: 1");
        linesLabel = new JLabel("Линии: 0");

        scoreLabel.setFont(new Font("Arial", Font.BOLD, 16));
        levelLabel.setFont(new Font("Arial", Font.BOLD, 16));
        linesLabel.setFont(new Font("Arial", Font.BOLD, 16));

        // Добавляем отображение следующей фигуры
        JLabel nextLabel = new JLabel("Следующая:");
        nextLabel.setFont(new Font("Arial", Font.BOLD, 14));
        panel.add(nextLabel);

        // Панель для следующей фигуры
        JPanel nextPiecePanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawNextPiece(g);
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(100, 100);
            }
        };
        nextPiecePanel.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        panel.add(Box.createRigidArea(new Dimension(0, 5)));
        panel.add(nextPiecePanel);
        panel.add(Box.createRigidArea(new Dimension(0, 15)));
        panel.add(scoreLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(levelLabel);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));
        panel.add(linesLabel);

        return panel;
    }

    private void drawNextPiece(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setColor(Color.BLACK);
        g2d.fillRect(0, 0, 100, 100);

        if (nextPiece >= 0) {
            int[][] shape = SHAPES[nextPiece];
            int pieceSize = shape.length;
            int blockSize = 20;

            // Центрируем фигуру
            int startX = (100 - pieceSize * blockSize) / 2;
            int startY = (100 - pieceSize * blockSize) / 2;

            Color pieceColor = COLORS[nextPiece + 1];

            for (int i = 0; i < pieceSize; i++) {
                for (int j = 0; j < pieceSize; j++) {
                    if (shape[i][j] != 0) {
                        g2d.setColor(pieceColor);
                        g2d.fillRect(startX + j * blockSize, startY + i * blockSize, blockSize, blockSize);
                        g2d.setColor(pieceColor.darker());
                        g2d.drawRect(startX + j * blockSize, startY + i * blockSize, blockSize, blockSize);
                    }
                }
            }
        }
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel();

        startButton = new JButton("Старт");
        pauseButton = new JButton("Пауза");

        startButton.addActionListener(e -> startGame());
        pauseButton.addActionListener(e -> togglePause());

        panel.add(startButton);
        panel.add(pauseButton);

        return panel;
    }

    private void setupKeyBindings() {
        InputMap inputMap = gamePanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = gamePanel.getActionMap();

        // Движение влево
        inputMap.put(KeyStroke.getKeyStroke("LEFT"), "left");
        actionMap.put("left", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!gameOver && !isPaused && gameTimer != null && gameTimer.isRunning()) {
                    moveLeft();
                }
            }
        });

        // Движение вправо
        inputMap.put(KeyStroke.getKeyStroke("RIGHT"), "right");
        actionMap.put("right", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!gameOver && !isPaused && gameTimer != null && gameTimer.isRunning()) {
                    moveRight();
                }
            }
        });

        // Вращение
        inputMap.put(KeyStroke.getKeyStroke("UP"), "rotate");
        actionMap.put("rotate", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!gameOver && !isPaused && gameTimer != null && gameTimer.isRunning()) {
                    rotatePiece();
                }
            }
        });

        // Ускоренное падение
        inputMap.put(KeyStroke.getKeyStroke("DOWN"), "down");
        actionMap.put("down", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!gameOver && !isPaused && gameTimer != null && gameTimer.isRunning()) {
                    moveDown();
                }
            }
        });

        // Мгновенное падение
        inputMap.put(KeyStroke.getKeyStroke("SPACE"), "drop");
        actionMap.put("drop", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!gameOver && !isPaused && gameTimer != null && gameTimer.isRunning()) {
                    dropPiece();
                }
            }
        });

        // Пауза
        inputMap.put(KeyStroke.getKeyStroke("P"), "pause");
        actionMap.put("pause", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                togglePause();
            }
        });
    }

    private void startGame() {
        if (gameTimer != null && gameTimer.isRunning()) {
            gameTimer.stop();
        }

        gameOver = false;
        isPaused = false;
        score = 0;
        level = 1;
        linesCleared = 0;

        initBoard();
        spawnNewPiece();

        gameTimer = new Timer(getDelay(), e -> {
            if (!gameOver && !isPaused) {
                moveDown();
            }
        });

        gameTimer.start();

        updateLabels();
        gamePanel.repaint();
        pauseButton.setText("Пауза");
    }

    private void togglePause() {
        if (gameTimer != null && gameTimer.isRunning()) {
            isPaused = !isPaused;
            pauseButton.setText(isPaused ? "Продолжить" : "Пауза");
            gamePanel.repaint();
        }
    }

    private void spawnNewPiece() {
        currentPiece = nextPiece;
        nextPiece = random.nextInt(SHAPES.length);

        // Устанавливаем цвета (добавляем 1, так как в массиве COLORS первый элемент для пустых клеток)
        currentColor = COLORS[currentPiece + 1];
        nextColor = COLORS[nextPiece + 1];

        currentRotation = 0;
        currentX = BOARD_WIDTH / 2 - getPieceWidth() / 2;
        currentY = 0;

        // Проверка на проигрыш
        if (!isValidPosition()) {
            gameOver = true;
            if (gameTimer != null) {
                gameTimer.stop();
            }
            JOptionPane.showMessageDialog(this, "Игра окончена! Финальный счет: " + score, "Конец игры", JOptionPane.INFORMATION_MESSAGE);
        }

        // Обновляем отображение следующей фигуры
        gamePanel.repaint();
        getContentPane().repaint();
    }

    private void moveLeft() {
        currentX--;
        if (!isValidPosition()) {
            currentX++;
        }
        gamePanel.repaint();
    }

    private void moveRight() {
        currentX++;
        if (!isValidPosition()) {
            currentX--;
        }
        gamePanel.repaint();
    }

    private void moveDown() {
        currentY++;
        if (!isValidPosition()) {
            currentY--;
            mergePiece();
            clearLines();
            spawnNewPiece();
        }
        gamePanel.repaint();
    }

    private void dropPiece() {
        while (isValidPosition()) {
            currentY++;
        }
        currentY--;
        mergePiece();
        clearLines();
        spawnNewPiece();
        gamePanel.repaint();
    }

    private void rotatePiece() {
        int oldRotation = currentRotation;
        currentRotation = (currentRotation + 1) % 4;

        if (!isValidPosition()) {
            currentX--;
            if (!isValidPosition()) {
                currentX += 2;
                if (!isValidPosition()) {
                    currentX--;
                    currentRotation = oldRotation;
                }
            }
        }
        gamePanel.repaint();
    }

    private boolean isValidPosition() {
        int[][] shape = getCurrentShape();

        for (int i = 0; i < shape.length; i++) {
            for (int j = 0; j < shape[i].length; j++) {
                if (shape[i][j] != 0) {
                    int boardX = currentX + j;
                    int boardY = currentY + i;

                    if (boardX < 0 || boardX >= BOARD_WIDTH ||
                            boardY >= BOARD_HEIGHT ||
                            (boardY >= 0 && board[boardY][boardX] != 0)) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private void mergePiece() {
        int[][] shape = getCurrentShape();

        for (int i = 0; i < shape.length; i++) {
            for (int j = 0; j < shape[i].length; j++) {
                if (shape[i][j] != 0) {
                    int boardX = currentX + j;
                    int boardY = currentY + i;

                    if (boardY >= 0) {
                        board[boardY][boardX] = currentPiece + 1;
                    }
                }
            }
        }
    }

    private void clearLines() {
        int linesToClear = 0;

        for (int y = BOARD_HEIGHT - 1; y >= 0; y--) {
            boolean lineComplete = true;

            for (int x = 0; x < BOARD_WIDTH; x++) {
                if (board[y][x] == 0) {
                    lineComplete = false;
                    break;
                }
            }

            if (lineComplete) {
                linesToClear++;
                for (int yy = y; yy > 0; yy--) {
                    System.arraycopy(board[yy - 1], 0, board[yy], 0, BOARD_WIDTH);
                }
                for (int x = 0; x < BOARD_WIDTH; x++) {
                    board[0][x] = 0;
                }

                y++;
            }
        }

        if (linesToClear > 0) {
            int points = 0;
            switch (linesToClear) {
                case 1: points = 100 * level; break;
                case 2: points = 300 * level; break;
                case 3: points = 500 * level; break;
                case 4: points = 800 * level; break;
            }

            score += points;
            linesCleared += linesToClear;
            level = linesCleared / 10 + 1;

            // Обновление скорости
            if (gameTimer != null) {
                gameTimer.setDelay(getDelay());
            }

            updateLabels();
        }
    }

    private int[][] getCurrentShape() {
        int[][] shape = SHAPES[currentPiece];
        int size = shape.length;
        int[][] rotated = new int[size][size];
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                switch (currentRotation) {
                    case 0: rotated[i][j] = shape[i][j]; break;
                    case 1: rotated[i][j] = shape[size - 1 - j][i]; break;
                    case 2: rotated[i][j] = shape[size - 1 - i][size - 1 - j]; break;
                    case 3: rotated[i][j] = shape[j][size - 1 - i]; break;
                }
            }
        }
        return rotated;
    }

    private int getPieceWidth() {
        return getCurrentShape()[0].length;
    }

    private int getDelay() {
        return Math.max(50, INITIAL_DELAY - (level - 1) * 50);
    }

    private void updateLabels() {
        scoreLabel.setText("Счет: " + score);
        levelLabel.setText("Уровень: " + level);
        linesLabel.setText("Линии: " + linesCleared);
        gamePanel.repaint();
    }

    private class GamePanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;

            g2d.setColor(Color.BLACK);
            g2d.fillRect(0, 0, getWidth(), getHeight());

            g2d.setColor(Color.DARK_GRAY);
            for (int i = 0; i <= BOARD_WIDTH; i++) {
                g2d.drawLine(i * CELL_SIZE, 0, i * CELL_SIZE, BOARD_HEIGHT * CELL_SIZE);
            }
            for (int i = 0; i <= BOARD_HEIGHT; i++) {
                g2d.drawLine(0, i * CELL_SIZE, BOARD_WIDTH * CELL_SIZE, i * CELL_SIZE);
            }

            for (int y = 0; y < BOARD_HEIGHT; y++) {
                for (int x = 0; x < BOARD_WIDTH; x++) {
                    int pieceIndex = board[y][x];
                    if (pieceIndex > 0 && pieceIndex < COLORS.length) {
                        drawBlock(g2d, x, y, COLORS[pieceIndex]);
                    }
                }
            }

            if (!gameOver) {
                int[][] shape = getCurrentShape();
                for (int i = 0; i < shape.length; i++) {
                    for (int j = 0; j < shape[i].length; j++) {
                        if (shape[i][j] != 0) {
                            int drawX = currentX + j;
                            int drawY = currentY + i;

                            if (drawY >= 0) {
                                drawBlock(g2d, drawX, drawY, currentColor);
                            }
                        }
                    }
                }
            }

            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 20));

            if (gameOver) {
                g2d.drawString("ИГРА ОКОНЧЕНА", 50, 100);
                g2d.drawString("Нажмите Старт", 50, 130);
            } else if (isPaused) {
                g2d.drawString("ПАУЗА", 50, 100);
            }

            g2d.setFont(new Font("Arial", Font.PLAIN, 12));
            g2d.drawString("Управление:", 10, BOARD_HEIGHT * CELL_SIZE + 20);
            g2d.drawString("← → - движение", 10, BOARD_HEIGHT * CELL_SIZE + 35);
            g2d.drawString("↑ - вращение", 10, BOARD_HEIGHT * CELL_SIZE + 50);
            g2d.drawString("↓ - ускорить", 10, BOARD_HEIGHT * CELL_SIZE + 65);
            g2d.drawString("Пробел - сбросить", 10, BOARD_HEIGHT * CELL_SIZE + 80);
            g2d.drawString("P - пауза", 10, BOARD_HEIGHT * CELL_SIZE + 95);
        }

        private void drawBlock(Graphics2D g2d, int x, int y, Color color) {
            if (color == null) return;

            // Основной цвет блока
            g2d.setColor(color);
            g2d.fillRect(x * CELL_SIZE + 1, y * CELL_SIZE + 1, CELL_SIZE - 2, CELL_SIZE - 2);

            // Светлая часть (верх-лево)
            g2d.setColor(color.brighter());
            g2d.drawLine(x * CELL_SIZE, y * CELL_SIZE, x * CELL_SIZE, y * CELL_SIZE + CELL_SIZE - 1);
            g2d.drawLine(x * CELL_SIZE, y * CELL_SIZE, x * CELL_SIZE + CELL_SIZE - 1, y * CELL_SIZE);

            // Темная часть (низ-право)
            g2d.setColor(color.darker());
            g2d.drawLine(x * CELL_SIZE + 1, y * CELL_SIZE + CELL_SIZE - 1, x * CELL_SIZE + CELL_SIZE - 1, y * CELL_SIZE + CELL_SIZE - 1);
            g2d.drawLine(x * CELL_SIZE + CELL_SIZE - 1, y * CELL_SIZE + 1, x * CELL_SIZE + CELL_SIZE - 1, y * CELL_SIZE + CELL_SIZE - 1);

            // Обводка
            g2d.setColor(Color.BLACK);
            g2d.drawRect(x * CELL_SIZE, y * CELL_SIZE, CELL_SIZE, CELL_SIZE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main());
    }
}