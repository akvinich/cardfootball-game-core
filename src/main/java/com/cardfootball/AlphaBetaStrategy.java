package com.cardfootball;

import java.util.*;

public class AlphaBetaStrategy {
    private static final int MAX_DEPTH = 5;

// Основной метод поиска лучшего хода
    public Cell getBestMove(Game game, boolean maximizingPlayer) {
        // maximizingPlayer указывает, является ли текущий игрок тем, кто максимизирует оценку (игрок 1).
        // Используется для согласования логики минимакса: на каждом уровне дерева рекурсии
        // мы переключаемся между максимизацией и минимизацией в зависимости от игрока.
        List<Cell> moves = new ArrayList<>(game.getAvailableCells());
        List<Cell> bestMoves = new ArrayList<>();

        Set<Cell> hiddenCells = game.getBoard().getHiddenCells(); // Скрытые ячейки
        // Несуществующая ячейка - сброс и переход хода
        if (moves.isEmpty()) return new Cell('J', 8);
        
        // Находим ячейки из moves, которых нет в hiddenCells
        List<Cell> visibleMoves = new ArrayList<>();
        for (Cell move : moves) {
            if (!hiddenCells.contains(move)) {
                visibleMoves.add(move);
            }
        }

        Random random = new Random();
        // Если есть такие ячейки, выбираем случайно из них, иначе — из всех доступных ходов
        List<Cell> selection = !visibleMoves.isEmpty() ? visibleMoves : moves;
        return selection.get(random.nextInt(selection.size()));
    }

    // Алгоритм альфа-бета отсечения
    private double alphaBeta(Game game, int depth, double alpha, double beta, boolean maximizingPlayer) {

        List<Cell> moves = new ArrayList<>(game.getAvailableCells());
        if (moves.isEmpty()) {
            Game nextGame = new Game(game);
            return alphaBeta(nextGame, depth - 1, alpha, beta, !maximizingPlayer);
        }

        if (maximizingPlayer) {
            double maxEval = Double.NEGATIVE_INFINITY;
            for (Cell move : moves) {
                Game simulated = simulateMove(game, move);
                double eval = alphaBeta(simulated, depth - 1, alpha, beta, false);
                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) break;
            }
            return maxEval;
        } else {
            double minEval = Double.POSITIVE_INFINITY;
            for (Cell move : moves) {
                Game simulated = simulateMove(game, move);
                double eval = alphaBeta(simulated, depth - 1, alpha, beta, true);
                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                if (beta <= alpha) break;
            }
            return minEval;
        }
    }

    // Симуляция хода — создание нового экземпляра игры с применённым ходом
    private Game simulateMove(Game original, Cell move) {
        Game sim = new Game(original);
        // Применяем ход
        sim.processTurn(move);

        return sim;
    }
}