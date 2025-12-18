package com.epitech.chess;

import java.util.ArrayList;

/**
 * Defines a strategy for validating a piece's move.
 * This is an application of the Strategy design pattern.
 */
public interface MoveStrategy {
    /**
     * Generates a list of all possible moves for a piece from a given position.
     * This method encapsulates the movement logic for a specific piece type.
     * @return A list of valid destination coordinates [row, col].
     */
    ArrayList<int[]> generateMoves(Board board, Piece piece, int fromRow, int fromCol);
}