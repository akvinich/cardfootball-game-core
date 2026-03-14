package com.cardfootball;

// Класс ячейки на поле
record Cell(char column, int row) {
    @Override
    public String toString() {
        return "" + column + row;
    }
}
