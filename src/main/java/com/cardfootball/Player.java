package com.cardfootball;

import java.util.ArrayList;
import java.util.List;

// Игрок
class Player {
    private final String name;
    private final List<Card> hand;
    private final int goalRow; // строка ворот (1 или 5)
    private int score;
    private Cell currentCell; // текущая ячейка на доске
    private int movesThisTurn; // счетчик перемещений в рамках одного хода
    
    public Player(Player player) {
        this.name = player.name;
        this.hand = new ArrayList<>(player.hand);
        this.goalRow = player.goalRow;
        this.score = player.score;
        this.currentCell = player.currentCell;
        this.movesThisTurn = player.movesThisTurn;
    }

    public Player(String name, int goalRow) {
        this.name = name;
        this.hand = new ArrayList<>();
        this.goalRow = goalRow;
        this.score = 0;
        this.currentCell = null; // изначально не на доске
        this.movesThisTurn = 0;
    }

    public void setCurrentCell(Cell cell) {
        this.currentCell = cell;
    }

    public Cell getCurrentCell() {
        return currentCell;
    }
    
    public Card removeTopCard() {
        if (hand.isEmpty()) {
            return null;
        }
        return hand.remove(hand.size() - 1);
    }

    public void addCard(Card card) {
        hand.add(card);
    }

    public Card playCard(int index) {
        return hand.remove(index);
    }

    public List<Card> getHand() {
        return List.copyOf(hand); // неизменяемая копия
    }

    public int getGoalRow() {
        return goalRow;
    }

    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    public void incrementScore() {
        score++;
    }

    @Override
    public String toString() {
        return name + " [score: " + score + ", hand: " + hand.size() + " cards, position: " + (currentCell != null ? currentCell : "off-board") + "]";
    }

    public boolean hasCards() {
        return !hand.isEmpty();
    }

    // Метод для получения количества перемещений в текущем ходу
    public int getMovesThisTurn() {
        return movesThisTurn;
    }

    // Метод для увеличения счетчика перемещений
    public void incrementMoves() {
        this.movesThisTurn++;
    }

    // Метод для сброса счетчика перемещений в начале следующего хода
    public void resetMovesThisTurn() {
        this.movesThisTurn = 0;
    }
}