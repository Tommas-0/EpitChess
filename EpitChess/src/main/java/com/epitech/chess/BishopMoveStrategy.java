package com.epitech.chess;

import java.util.ArrayList;

/**
 * Implements the movement strategy for a Bishop.
 * Bishops move any number of vacant squares diagonally.
 */
public class BishopMoveStrategy implements MoveStrategy {
    @Override
    public ArrayList<int[]> generateMoves(Board board, Piece piece, int fromRow, int fromCol) {
        ArrayList<int[]> moves = new ArrayList<>();
        // Directions for a bishop: four diagonals
        int[][] directions = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};

        for (int[] dir : directions) {
            int dRow = dir[0];
            int dCol = dir[1];

            for (int i = 1; i < Board.BOARD_SIZE; i++) {
                int toRow = fromRow + i * dRow;
                int toCol = fromCol + i * dCol;

                if (toRow < 0 || toRow >= Board.BOARD_SIZE || toCol < 0 || toCol >= Board.BOARD_SIZE) {
                    break;
                }

                Piece destinationPiece = board.getPiece(toRow, toCol);
                if (destinationPiece == null) {
                    moves.add(new int[]{toRow, toCol});
                } else {
                    if (destinationPiece.getColor() != piece.getColor()) {
                        moves.add(new int[]{toRow, toCol});
                    }
                    break; // Path is blocked by a piece (friendly or opponent)
                }
            }
        }
        return moves;
    }
}