package com.epitech.chess;

import java.util.ArrayList;
/**
 * Implements the movement strategy for a King.
 * A King moves one square in any direction (horizontally, vertically, or diagonally).
 */
public class KingMoveStrategy implements MoveStrategy {

    @Override
    public ArrayList<int[]> generateMoves(Board board, Piece piece, int fromRow, int fromCol) {
        ArrayList<int[]> moves = new ArrayList<>();
        int[][] directions = {
            {-1, -1}, {-1, 0}, {-1, 1},
            {0, -1},           {0, 1},
            {1, -1}, {1, 0}, {1, 1}
        };

        for (int[] dir : directions) {
            int toRow = fromRow + dir[0];
            int toCol = fromCol + dir[1];

            if (toRow >= 0 && toRow < Board.BOARD_SIZE && toCol >= 0 && toCol < Board.BOARD_SIZE) {
                Piece destinationPiece = board.getPiece(toRow, toCol);
                if (destinationPiece == null || destinationPiece.getColor() != piece.getColor()) {
                    moves.add(new int[]{toRow, toCol});
                }
            }
        }
        return moves;
    }
}