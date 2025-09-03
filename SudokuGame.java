import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

public class SudokuGame extends JFrame {
    private JTextField[][] cells = new JTextField[9][9];
    private int[][] solution = new int[9][9];
    private int[][] puzzle = new int[9][9];
    private int difficulty = 40; // número de células preenchidas (quanto maior, mais fácil)

    public SudokuGame() {
        setTitle("Sudoku Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 650);
        setLocationRelativeTo(null);

        // Painel principal
        JPanel mainPanel = new JPanel(new BorderLayout());

        // Painel do tabuleiro
        JPanel boardPanel = new JPanel(new GridLayout(9, 9, 1, 1));
        boardPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        boardPanel.setBackground(Color.BLACK);

        // Criar células
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                cells[row][col] = new JTextField();
                cells[row][col].setHorizontalAlignment(JTextField.CENTER);
                cells[row][col].setFont(new Font("Arial", Font.BOLD, 20));

                // Definir cores alternadas para os blocos 3x3
                if ((row / 3 + col / 3) % 2 == 0) {
                    cells[row][col].setBackground(new Color(240, 240, 240));
                } else {
                    cells[row][col].setBackground(new Color(220, 220, 255));
                }

                // Adicionar listener para validação de entrada
                cells[row][col].addKeyListener(new SudokuKeyListener(row, col));

                boardPanel.add(cells[row][col]);
            }
        }

        // Painel de controles
        JPanel controlPanel = new JPanel(new FlowLayout());

        JButton newGameBtn = new JButton("Novo Jogo");
        newGameBtn.addActionListener(e -> newGame());

        JButton checkBtn = new JButton("Verificar");
        checkBtn.addActionListener(e -> checkSolution());

        JButton solveBtn = new JButton("Resolver");
        solveBtn.addActionListener(e -> showSolution());

        JButton difficultyBtn = new JButton("Dificuldade");
        difficultyBtn.addActionListener(e -> changeDifficulty());

        controlPanel.add(newGameBtn);
        controlPanel.add(checkBtn);
        controlPanel.add(solveBtn);
        controlPanel.add(difficultyBtn);

        mainPanel.add(boardPanel, BorderLayout.CENTER);
        mainPanel.add(controlPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Gerar um novo jogo
        newGame();
    }

    private void newGame() {
        generateSolution();
        generatePuzzle();
        updateBoard();
    }

    private void generateSolution() {
        // Inicializar com zeros
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 9; j++) {
                solution[i][j] = 0;
            }
        }

        // Preencher a diagonal de blocos 3x3
        fillDiagonal();

        // Preencher o resto
        fillRemaining(0, 3);
    }

    private void fillDiagonal() {
        for (int i = 0; i < 9; i += 3) {
            fillBox(i, i);
        }
    }

    private void fillBox(int row, int col) {
        Random rand = new Random();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                int num;
                do {
                    num = rand.nextInt(9) + 1;
                } while (!isValidInBox(row, col, num));

                solution[row + i][col + j] = num;
            }
        }
    }

    private boolean isValidInBox(int row, int col, int num) {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (solution[row + i][col + j] == num) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean fillRemaining(int i, int j) {
        if (j >= 9 && i < 8) {
            i = i + 1;
            j = 0;
        }
        if (i >= 9 && j >= 9) {
            return true;
        }
        if (i < 3) {
            if (j < 3) {
                j = 3;
            }
        } else if (i < 6) {
            if (j == (int) (i / 3) * 3) {
                j = j + 3;
            }
        } else {
            if (j == 6) {
                i = i + 1;
                j = 0;
                if (i >= 9) {
                    return true;
                }
            }
        }

        for (int num = 1; num <= 9; num++) {
            if (isValid(i, j, num)) {
                solution[i][j] = num;
                if (fillRemaining(i, j + 1)) {
                    return true;
                }
                solution[i][j] = 0;
            }
        }
        return false;
    }

    private boolean isValid(int row, int col, int num) {
        // Verificar linha
        for (int i = 0; i < 9; i++) {
            if (solution[row][i] == num) {
                return false;
            }
        }

        // Verificar coluna
        for (int i = 0; i < 9; i++) {
            if (solution[i][col] == num) {
                return false;
            }
        }

        // Verificar bloco 3x3
        int boxRow = row - row % 3;
        int boxCol = col - col % 3;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (solution[boxRow + i][boxCol + j] == num) {
                    return false;
                }
            }
        }

        return true;
    }

    private void generatePuzzle() {
        // Copiar a solução
        for (int i = 0; i < 9; i++) {
            System.arraycopy(solution[i], 0, puzzle[i], 0, 9);
        }

        // Remover números para criar o puzzle
        Random rand = new Random();
        int cellsToRemove = 81 - difficulty;

        while (cellsToRemove > 0) {
            int row = rand.nextInt(9);
            int col = rand.nextInt(9);

            if (puzzle[row][col] != 0) {
                puzzle[row][col] = 0;
                cellsToRemove--;
            }
        }
    }

    private void updateBoard() {
        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                if (puzzle[row][col] != 0) {
                    cells[row][col].setText(String.valueOf(puzzle[row][col]));
                    cells[row][col].setEditable(false);
                    cells[row][col].setBackground(new Color(200, 200, 200));
                } else {
                    cells[row][col].setText("");
                    cells[row][col].setEditable(true);
                    if ((row / 3 + col / 3) % 2 == 0) {
                        cells[row][col].setBackground(new Color(240, 240, 240));
                    } else {
                        cells[row][col].setBackground(new Color(220, 220, 255));
                    }
                }
                cells[row][col].setForeground(Color.BLACK);
            }
        }
    }

    private void checkSolution() {
        boolean correct = true;

        for (int row = 0; row < 9; row++) {
            for (int col = 0; col < 9; col++) {
                String text = cells[row][col].getText();
                if (text.isEmpty()) {
                    correct = false;
                    cells[row][col].setBackground(Color.YELLOW);
                } else {
                    int value = Integer.parseInt(text);
                    if (value != solution[row][col]) {
                        correct = false;
                        cells[row][col].setBackground(Color.PINK);
                    } else {
                        if ((row / 3 + col / 3) % 2 == 0) {
                            cells[row][col].setBackground(new Color(240, 240, 240));
                        } else {
                            cells[row][col].setBackground(new Color(220, 220, 255));
                        }
                    }
                }
            }
        }

        if (correct) {
            JOptionPane.showMessageDialog(this, "Parabéns! Você resolveu o Sudoku corretamente!", "Vitória",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Há erros no seu Sudoku. Verifique as células destacadas.", "Atenção",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void showSolution() {
        int response = JOptionPane.showConfirmDialog(this,
                "Tem certeza que deseja ver a solução? Isso encerrará o jogo atual.",
                "Resolver Sudoku",
                JOptionPane.YES_NO_OPTION);

        if (response == JOptionPane.YES_OPTION) {
            for (int row = 0; row < 9; row++) {
                for (int col = 0; col < 9; col++) {
                    cells[row][col].setText(String.valueOf(solution[row][col]));
                    cells[row][col].setEditable(false);
                    cells[row][col].setBackground(new Color(200, 255, 200));
                }
            }
        }
    }

    private void changeDifficulty() {
        String[] options = { "Fácil (50 números)", "Médio (40 números)", "Difícil (30 números)",
                "Expert (25 números)" };
        int choice = JOptionPane.showOptionDialog(this,
                "Selecione a dificuldade:",
                "Dificuldade",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[1]);

        switch (choice) {
            case 0:
                difficulty = 50;
                break;
            case 1:
                difficulty = 40;
                break;
            case 2:
                difficulty = 30;
                break;
            case 3:
                difficulty = 25;
                break;
            default:
                difficulty = 40;
        }

        newGame();
    }

    // Listener para validar a entrada do usuário
    private class SudokuKeyListener extends KeyAdapter {
        private int row, col;

        public SudokuKeyListener(int row, int col) {
            this.row = row;
            this.col = col;
        }

        @Override
        public void keyPressed(KeyEvent e) {
            JTextField source = (JTextField) e.getSource();

            // Permitir apenas números de 1 a 9 e teclas de controle
            if (e.getKeyChar() >= '1' && e.getKeyChar() <= '9') {
                source.setText(String.valueOf(e.getKeyChar()));

                // Mover para a próxima célula automaticamente
                moveToNextCell();
            } else if (e.getKeyCode() == KeyEvent.VK_BACK_SPACE || e.getKeyCode() == KeyEvent.VK_DELETE) {
                source.setText("");
            } else if (e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_RIGHT ||
                    e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_DOWN ||
                    e.getKeyCode() == KeyEvent.VK_TAB || e.getKeyCode() == KeyEvent.VK_ENTER) {
                // Permitir navegação com teclado
            } else {
                e.consume(); // Ignorar outras teclas
            }
        }

        private void moveToNextCell() {
            int nextRow = row;
            int nextCol = col + 1;

            if (nextCol >= 9) {
                nextCol = 0;
                nextRow++;

                if (nextRow >= 9) {
                    nextRow = 0;
                }
            }

            cells[nextRow][nextCol].requestFocus();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            SudokuGame game = new SudokuGame();
            game.setVisible(true);
        });
    }
}