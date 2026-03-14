package com.cardfootball;

// Класс карты
record Card(int number, Suit suit) {
    @Override
    public String toString() {
        return number + "(" + suit + ")";
    }
}