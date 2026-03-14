package com.cardfootball;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

// Класс поля 5x4
class GameBoard {
    private final Map<Cell, Card> board;
    private final Set<Cell> hiddenCells;

    public GameBoard() {
        this.board = new HashMap<>();
        this.hiddenCells = new HashSet<>();
        char[] columns = {'A', 'B', 'C', 'D'};
        for (int row = 1; row <= 5; row++) {
            for (char col : columns) {
                Cell cell = new Cell(col, row);
                hiddenCells.add(cell);
            }
        }
    }

    public void placeCard(Cell cell, Card card) {
        if (!board.containsKey(cell)) {
            board.put(cell, card);
           // hiddenCells.remove(cell);
        }
    }

    public boolean isCellHidden(Cell cell) {
        return hiddenCells.contains(cell);
    }

    public Card getCard(Cell cell) {
        return board.get(cell);
    }

    public boolean isOpen(Cell cell) {
        return !isCellHidden(cell);
    }

    public void reveal(Cell cell) {
        if (board.containsKey(cell)) {
            hiddenCells.remove(cell);
        }
    }

    public Set<Cell> getHiddenCells() {
        return Set.copyOf(hiddenCells);
    }

    public Set<Cell> getOpenCells() {
        return board.keySet().stream()
                .filter(cell -> !hiddenCells.contains(cell))
                .collect(java.util.stream.Collectors.toSet());
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("   ---A---\t---B---\t---C---\t---D---\n");
        for (int row = 1; row <= 5; row++) {
            sb.append(row).append(": ");
            for (char col : new char[]{'A', 'B', 'C', 'D'}) {
                Cell cell = new Cell(col, row);
                if (hiddenCells.contains(cell)) {
                    sb.append("[?????]\t");
                } else {
                    sb.append(board.get(cell)).append("\t");
                }
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    public boolean isCellRevealed(Cell cell) {
            return !hiddenCells.contains(cell);
    }

    public Card revealCard(Cell cell) {
        if (board.containsKey(cell)) {
            hiddenCells.remove(cell);
            return board.get(cell);
        }
        return null;
    }

    public GameBoard copy() {
        GameBoard newBoard = new GameBoard();
        for (int row = 1; row <= 5; row++) {
            for (char col = 'A'; col <= 'D'; col++) {
                Cell cell = new Cell(col, row);
                if (board.containsKey(cell)) {
                    newBoard.board.put(cell, board.get(cell)); // предполагается иммутабельность Card
                }
            }
        }
        return newBoard;
    }

}
