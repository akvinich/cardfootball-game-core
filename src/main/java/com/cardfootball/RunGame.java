package com.cardfootball;

public class RunGame {
    private static final String PLAYER_ONE_NAME = "Alice";
    private static final String PLAYER_TWO_NAME = "Bob";
    public static void main(String[] args) {
        Game game = new Game(PLAYER_ONE_NAME, PLAYER_TWO_NAME);
        System.out.println(game.getStatus());
        while (!game.isGameOver()) {
            System.out.println("Карта игрока: " + game.getCurrentPlayer().getName() + " - "  + game.startTurn());
            System.out.println("Игроку " + game.getCurrentPlayer().getName() + " доступны клетки: " + game.getAvailableCells());
            String currentPlayerName = game.getCurrentPlayerName();
            Cell inputCell = null;
            while (currentPlayerName.equals(game.getCurrentPlayerName())) {
                if (game.isGameOver()) break;
                inputCell = getPlayerInput();
                game.processTurn(inputCell);
                System.out.println(game.getStatus());
            }
        }
        System.out.println("Игра окончена! Победитель: " + game.getWinner());
    }

    private static Cell getPlayerInput() {
        java.util.Scanner scanner = new java.util.Scanner(System.in);
        String input = scanner.nextLine().trim().toUpperCase();
        char column = input.charAt(0);
        int row = Character.getNumericValue(input.charAt(1));
        return new Cell(column, row);
    }

}
