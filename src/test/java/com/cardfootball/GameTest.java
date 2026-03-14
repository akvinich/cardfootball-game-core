package com.cardfootball;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GameTest {

    private static final String PLAYER_ONE_NAME = "Alice";
    private static final String PLAYER_TWO_NAME = "Bob";
    private Game game;

    @BeforeEach
    void setUp() {
        game = new Game(PLAYER_ONE_NAME, PLAYER_TWO_NAME);
    }


}