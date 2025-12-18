package com.epitech.chess;

import java.util.ArrayList;
/**
 * Implements the movement strategy for a Queen.
 * A Queen combines the power of a Rook and a Bishop and can move any number of
 * vacant squares horizontally, vertically, or diagonally.
 */
public class QueenMoveStrategy implements MoveStrategy {

    private final RookMoveStrategy rookStrategy;
    private final BishopMoveStrategy bishopStrategy;

    public QueenMoveStrategy() {
        this.rookStrategy = new RookMoveStrategy();
        this.bishopStrategy = new BishopMoveStrategy();
    }

    @Override
    public ArrayList<int[]> generateMoves(Board board, Piece piece, int fromRow, int fromCol) {
        // A Queen's moves are the combination of a Rook's and a Bishop's moves.
        ArrayList<int[]> moves = new ArrayList<>();
        moves.addAll(rookStrategy.generateMoves(board, piece, fromRow, fromCol));
        moves.addAll(bishopStrategy.generateMoves(board, piece, fromRow, fromCol));
        return moves;
    }
}