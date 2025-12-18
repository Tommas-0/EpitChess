package com.epitech.chess;

import java.util.ArrayList;

public class KnightMoveStrategy implements MoveStrategy {
    @Override
    public ArrayList<int[]> generateMoves(Board board, Piece piece, int fromRow, int fromCol) {
        ArrayList<int[]> moves = new ArrayList<>();
        int[][] l_moves = {
            {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2},
            {1, -2}, {1, 2}, {2, -1}, {2, 1}
        };

        for (int[] move : l_moves) {
            int toRow = fromRow + move[0];
            int toCol = fromCol + move[1];

            if (toRow >= 0 && toRow < Board.BOARD_SIZE && toCol >= 0 && toCol < Board.BOARD_SIZE) {
                Piece destinationPiece = board.getPiece(toRow, toCol);
                // Knight can jump, so no path check needed. Just check destination.
                if (destinationPiece == null || destinationPiece.getColor() != piece.getColor()) {
                    moves.add(new int[]{toRow, toCol});
                }
            }
        }
        return moves;
    }
}