package com.cardfootball;

import java.util.*;

// Основной класс игры
public class Game {
    private final List<Card> deck;
    private final Player player1;
    private final Player player2;
    private GameBoard board;
    private Player currentPlayer;
    private Card currentTurnCard;
    private int turnNumber; // Новое поле: номер хода
    private Set<Cell> availableCells; // Добавлено: доступные ячейки для текущего игрока
// Конструктор копирования: создаёт новый объект Game на основе существующего
    public Game(Game other) {
        this.deck = new ArrayList<>(other.deck); // Копируем колоду
        this.board = other.board.copy(); // Предполагается, что у GameBoard есть метод copy()
        this.availableCells = new HashSet<>(other.availableCells); // Копируем множество доступных ячеек
        this.turnNumber = other.turnNumber; // Копируем номер хода

        // Копируем игроков (предполагается, что у Player есть конструктор копирования)
        this.player1 = new Player(other.getPlayer1());
        this.player2 = new Player(other.getPlayer2());

        // Устанавливаем текущего игрока в зависимости от того, кто был текущим
        this.currentPlayer = (other.currentPlayer == other.player1) ? this.player1 : this.player2;

        // Копируем текущую карту хода
        this.currentTurnCard = other.currentTurnCard;

        // При необходимости можно пересчитать доступные ячейки
        this.availableCells = getAvailableCells();
    }
    public Game(String playerName1, String playerName2) {
        this.deck = new ArrayList<>();
        this.board = new GameBoard();
        this.availableCells = this.getInitialAvailableCells();
        this.turnNumber = 0;

        // Создание колоды: 11 чисел × 4 масти = 44 карты
        for (int num = 1; num <= 11; num++) {
            for (Suit suit : Suit.values()) {
                deck.add(new Card(num, suit));
            }
        }

        // Тасуем колоду
        Collections.shuffle(deck);

        // Раздаем карты на поле: 5×4 = 20 карт
        char[] cols = {'A', 'B', 'C', 'D'};
        for (int row = 1; row <= 5; row++) {
            for (char col : cols) {
                Card card = deck.removeFirst();
                board.placeCard(new Cell(col, row), card);
            }
        }

        // Первым ходит всегда игрок 1
        boolean player1GoesFirst = true;
        int p1Goal = 5;
        int p2Goal = 1;

        this.player1 = new Player(playerName1, p1Goal);
        this.player2 = new Player(playerName2, p2Goal);
        this.currentPlayer = player1GoesFirst ? player1 : player2;

        // Остальные карты (24) делим между игроками (по 12)
        for (int i = 0; i < 12; i++) {
            player1.addCard(deck.removeFirst());
            player2.addCard(deck.removeFirst());
        }
        this.currentTurnCard = null;
    }

    // ... existing code ...

    // Основной метод обработки хода игрока
    public Set<Cell> processTurn(Cell selectedCell) {
        this.getStatus();
        Set<Cell> availableCells = getAvailableCells();

        // Если выбранная ячейка недоступна — сброс карты и переход хода
        if (!availableCells.contains(selectedCell)) {
            switchTurn();
            return getAvailableCells(); // Возвращаем доступные ячейки для следующего игрока
        }

        // Если ячейка ещё не открыта — открываем карту
        if (!board.isCellRevealed(selectedCell)) {
            Card revealedCard = board.revealCard(selectedCell);
            System.out.println("Revealed card: " + revealedCard);

            // Проверяем совпадение по числу или масти
            if (revealedCard.number() == currentTurnCard.number() ||
                revealedCard.suit() == currentTurnCard.suit()) {
                // Условие выполнено: игрок остаётся на этой ячейке
                currentPlayer.setCurrentCell(selectedCell);
                currentPlayer.incrementMoves();
            } else {
                // Условие не выполнено — карта сбрасывается, ход переходит
                switchTurn();
                currentPlayer.resetMovesThisTurn();
                return getAvailableCells();
            }
        } else {
            // Карта уже открыта и доступна — просто перемещаем игрока на эту ячейку
            currentPlayer.setCurrentCell(selectedCell);
            currentPlayer.incrementMoves();
        }

        // Проверка достижения целевой строки и начисление очков
        Cell currentCell = currentPlayer.getCurrentCell();
        if ((currentPlayer == player1 && currentCell.row() == 5) ||
            (currentPlayer == player2 && currentCell.row() == 1)) {
            currentPlayer.incrementScore();
            System.out.println("GOOOOOOOL! Player: " + currentPlayer.getName());
            currentPlayer.resetMovesThisTurn();
            switchTurn();

            return getAvailableCells();
        }

        return getAvailableCells(); // Новые доступные ячейки для текущего игрока
    }

// ... existing code ...
// Проверяет, закончились ли карты у обоих игроков
    public boolean isGameOver() {
        return !player1.hasCards() && !player2.hasCards() && currentPlayer == player1;
    }

    // Определяет победителя, если игра завершена
    public String getWinner() {
        if (!isGameOver()) {
            return null;
        }

        int score1 = player1.getScore();
        int score2 = player2.getScore();

        if (score1 > score2) {
            return player1.getName();
        } else if (score2 > score1) {
            return player2.getName();
        } else {
            return "Draw";
        }
    }

    // Обновлённый метод getStatus с проверкой окончания игры
    public String getStatus() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Game Status ===\n");

        if (isGameOver()) {
            sb.append("Game Over!\n");
            String winner = getWinner();
            if (winner.equals("Draw")) {
                sb.append("Result: Draw\n");
            } else {
                sb.append("Winner: ").append(winner).append("\n");
            }
            sb.append("Final Score: ").append(player1.getScore()).append(" vs ").append(player2.getScore()).append("\n");
        } else {
            sb.append("Current turn: ").append(currentPlayer.getName()).append("\n");
            sb.append("Score: ").append(player1).append(" vs ").append(player2).append("\n");
            sb.append("Your card: ").append(currentTurnCard).append("\n");
            if (turnNumber >= 1) {
                sb.append("Available cells: ").append(getAvailableCells()).append("\n");
            }
            sb.append("Board:\n").append(board);
        }
        return sb.toString();
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public Player getOpponent() {
        return currentPlayer == player1 ? player2 : player1;
    }

    public GameBoard getBoard() {
        return board;
    }

    public Player getPlayer1() {
        return player1;
    }

    public Player getPlayer2() {
        return player2;
    }

    public void switchTurn() {
        currentPlayer.setCurrentCell(null);
        currentPlayer = (currentPlayer == player1) ? player2 : player1;
    }

    // Начальные доступные ячейки для игрока, который ходит первым
    private Set<Cell> getInitialAvailableCells() {
        System.out.println("Initial available cells requested");
        return Set.of(new Cell('B', 3), new Cell('C', 3));
    }
    // Метод, который возвращает карту, открытую в начале хода
    public Card getCurrentTurnCard() {
        return currentTurnCard;
    }

    // Выбор ячейки игроком
    public boolean selectCell(Cell cell) {
        if (!board.isCellRevealed(cell)) {
            Card revealedCard = board.revealCard(cell);
            if (revealedCard.number() == currentTurnCard.number() ||
                    revealedCard.suit() == currentTurnCard.suit()) {
            }
            return true;
        }
        return false;
    }
    

    public Card startTurn() {
        turnNumber++;
        System.out.println("Starting turn " + turnNumber);
        if (!currentPlayer.hasCards()) {
            throw new IllegalStateException("No cards left for current player");
        }
        this.currentTurnCard = currentPlayer.removeTopCard();
        return currentTurnCard;
    }

    public String getCurrentPlayerName() {
        return currentPlayer.getName();
    }

    // Получение списка доступных ячеек для текущего игрока
    public Set<Cell> getAvailableCells() {

        if (turnNumber == 1 && currentPlayer.getMovesThisTurn() == 0) {
            return getInitialAvailableCells();
        }

        Set<Cell> availableCells = new HashSet<>();
        int targetRow = currentPlayer.getGoalRow();
        Cell currentCell = currentPlayer.getCurrentCell();
        int currentRow = (currentCell != null) ? currentCell.row() : -1;

        // Определяем направление движения
        int rowStep = (targetRow > 1) ? 1 : -1; // Игрок 1 идет вниз (к строке 5), Игрок 2 — вверх (к строке 1)

        // Если игрок ещё не на поле — доступны ячейки начальной строки
        int startRow = (rowStep == 1) ? 1 : 5;
        if (currentRow == -1) {
            addCellsFromRow(availableCells, startRow);
        } else {
            // Игрок уже на поле — доступны ячейки следующей строки: прямо и по диагонали
            int nextRow = currentRow + rowStep;
            if (nextRow >= 1 && nextRow <= 5) {
                char col = currentCell.column();
                for (char c : new char[]{(char)(col - 1), col, (char)(col + 1)}) {
                    if (c >= 'A' && c <= 'D') {
                        Cell candidate = new Cell(c, nextRow);
                        addIfValid(availableCells, candidate);
                    }
                }
            }
        }

        return availableCells;
    }

    public Set<Cell> getNextTurnCellsFromCurrentCell(Cell currentCell) {

        Set<Cell> nextCells = new HashSet<>();
        int targetRow = currentPlayer.getGoalRow();
        int currentRow = (currentCell != null) ? currentCell.row() : -1;

        // Определяем направление движения
        int rowStep = (targetRow > 1) ? 1 : -1; // Игрок 1 идет вниз (к строке 5), Игрок 2 — вверх (к строке 1)

        // Если игрок ещё не на поле — доступны ячейки начальной строки
        int startRow = (rowStep == 1) ? 1 : 5;
        if (currentRow == -1) {
            addCellsFromRow(nextCells, startRow);
        } else {
            // Игрок уже на поле — доступны ячейки следующей строки: прямо и по диагонали
            int nextRow = currentRow + rowStep;
            if (nextRow >= 1 && nextRow <= 5) {
                char col = currentCell.column();
                for (char c : new char[]{(char)(col - 1), col, (char)(col + 1)}) {
                    if (c >= 'A' && c <= 'D') {
                        Cell candidate = new Cell(c, nextRow);
                        nextCells.add(candidate);
                    }
                }
            }
        }

        return nextCells;
    }

    // Добавляет все валидные ячейки из заданной строки
    private void addCellsFromRow(Set<Cell> cells, int row) {
        for (char col : new char[]{'A', 'B', 'C', 'D'}) {
            Cell cell = new Cell(col, row);
            addIfValid(cells, cell);
        }
    }

    // Проверяет условие совпадения масти или числа и добавляет ячейку в список доступных
    private void addIfValid(Set<Cell> cells, Cell cell) {
        if (!board.isCellRevealed(cell)) {
            cells.add(cell);
        } else {
            Card boardCard = board.getCard(cell);
            if (boardCard.number() == currentTurnCard.number() ||
                boardCard.suit() == currentTurnCard.suit()) {
                cells.add(cell);
            }
        }
    }
}