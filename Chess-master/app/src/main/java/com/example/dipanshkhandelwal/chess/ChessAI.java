package com.example.dipanshkhandelwal.chess;

import com.example.dipanshkhandelwal.chess.Pieces.Bishop;
import com.example.dipanshkhandelwal.chess.Pieces.King;
import com.example.dipanshkhandelwal.chess.Pieces.Knight;
import com.example.dipanshkhandelwal.chess.Pieces.Pawn;
import com.example.dipanshkhandelwal.chess.Pieces.Piece;
import com.example.dipanshkhandelwal.chess.Pieces.Queen;
import com.example.dipanshkhandelwal.chess.Pieces.Rook;

import java.util.ArrayList;
import java.util.List;

/**
 * Chess AI using Minimax with Alpha-Beta Pruning.
 * AI always plays as BLACK (isWhite = false).
 * Depth = 3 for a good balance of speed and strength.
 */
public class ChessAI {

    private static final int DEPTH = 3;

    // Piece material values
    private static final int VAL_KING   = 9000;
    private static final int VAL_QUEEN  = 900;
    private static final int VAL_ROOK   = 500;
    private static final int VAL_BISHOP = 330;
    private static final int VAL_KNIGHT = 320;
    private static final int VAL_PAWN   = 100;

    // Pawn positional bonuses (from black's perspective, indexed [x][y])
    private static final int[][] PAWN_TABLE = {
        {0,  5, 10, 20, 30, 40, 50, 0},
        {0,  5, 10, 20, 30, 40, 50, 0},
        {0,  5, 10, 20, 30, 40, 50, 0},
        {0,  5, 10, 25, 35, 45, 50, 0},
        {0,  5, 10, 25, 35, 45, 50, 0},
        {0,  5, 10, 20, 30, 40, 50, 0},
        {0,  5, 10, 20, 30, 40, 50, 0},
        {0,  5, 10, 20, 30, 40, 50, 0},
    };

    /**
     * Get the best move for black (AI).
     * @param board current board state
     * @return int[4] = {fromX, fromY, toX, toY}, or null if no moves
     */
    public int[] getBestMove(Position[][] board) {
        int bestScore = Integer.MIN_VALUE;
        int[] bestMove = null;

        List<int[]> moves = getAllMoves(board, false); // false = black
        if (moves.isEmpty()) return null;

        Position[][] copy = copyBoard(board);

        for (int[] move : moves) {
            // Apply move
            Piece movedPiece = copy[move[0]][move[1]].getPiece();
            copy[move[2]][move[3]].setPiece(movedPiece);
            copy[move[0]][move[1]].setPiece(null);

            int score = minimax(copy, DEPTH - 1, Integer.MIN_VALUE, Integer.MAX_VALUE, false);

            // Undo move
            copy[move[0]][move[1]].setPiece(movedPiece);
            copy[move[2]][move[3]].setPiece(board[move[2]][move[3]].getPiece());

            if (score > bestScore) {
                bestScore = score;
                bestMove = move;
            }
        }
        return bestMove;
    }

    /**
     * Minimax with Alpha-Beta pruning.
     * maximizing = black (AI), minimizing = white (human)
     */
    private int minimax(Position[][] board, int depth, int alpha, int beta, boolean maximizing) {
        if (depth == 0) {
            return evaluateBoard(board);
        }

        if (maximizing) {
            int maxEval = Integer.MIN_VALUE;
            List<int[]> moves = getAllMoves(board, false);
            if (moves.isEmpty()) return evaluateBoard(board);

            for (int[] move : moves) {
                Piece moved = board[move[0]][move[1]].getPiece();
                Piece captured = board[move[2]][move[3]].getPiece();

                board[move[2]][move[3]].setPiece(moved);
                board[move[0]][move[1]].setPiece(null);

                int eval = minimax(board, depth - 1, alpha, beta, false);

                board[move[0]][move[1]].setPiece(moved);
                board[move[2]][move[3]].setPiece(captured);

                maxEval = Math.max(maxEval, eval);
                alpha = Math.max(alpha, eval);
                if (beta <= alpha) break;
            }
            return maxEval;
        } else {
            int minEval = Integer.MAX_VALUE;
            List<int[]> moves = getAllMoves(board, true);
            if (moves.isEmpty()) return evaluateBoard(board);

            for (int[] move : moves) {
                Piece moved = board[move[0]][move[1]].getPiece();
                Piece captured = board[move[2]][move[3]].getPiece();

                board[move[2]][move[3]].setPiece(moved);
                board[move[0]][move[1]].setPiece(null);

                int eval = minimax(board, depth - 1, alpha, beta, true);

                board[move[0]][move[1]].setPiece(moved);
                board[move[2]][move[3]].setPiece(captured);

                minEval = Math.min(minEval, eval);
                beta = Math.min(beta, eval);
                if (beta <= alpha) break;
            }
            return minEval;
        }
    }

    /**
     * Evaluate the board from black's perspective (positive = good for black).
     */
    private int evaluateBoard(Position[][] board) {
        int score = 0;
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                Piece p = board[x][y].getPiece();
                if (p == null) continue;
                int value = getPieceValue(p);
                // Add positional bonus for pawns
                if (p instanceof Pawn) {
                    value += PAWN_TABLE[x][p.isWhite() ? (7 - y) : y];
                }
                if (p.isWhite()) {
                    score -= value; // white is opponent
                } else {
                    score += value; // black is AI
                }
            }
        }
        return score;
    }

    private int getPieceValue(Piece p) {
        if (p instanceof King)   return VAL_KING;
        if (p instanceof Queen)  return VAL_QUEEN;
        if (p instanceof Rook)   return VAL_ROOK;
        if (p instanceof Bishop) return VAL_BISHOP;
        if (p instanceof Knight) return VAL_KNIGHT;
        if (p instanceof Pawn)   return VAL_PAWN;
        return 0;
    }

    /**
     * Get all legal moves for one color as a list of {fromX, fromY, toX, toY}.
     */
    private List<int[]> getAllMoves(Position[][] board, boolean forWhite) {
        List<int[]> moves = new ArrayList<>();
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                Piece p = board[x][y].getPiece();
                if (p == null || p.isWhite() != forWhite) continue;
                Coordinates from = new Coordinates(x, y);
                ArrayList<Coordinates> allowed = p.AllowedMoves(from, board);
                for (Coordinates to : allowed) {
                    moves.add(new int[]{x, y, to.getX(), to.getY()});
                }
            }
        }
        return moves;
    }

    /**
     * Deep copy the board (shares Piece references — pieces are not mutated during search).
     */
    private Position[][] copyBoard(Position[][] board) {
        Position[][] copy = new Position[8][8];
        for (int x = 0; x < 8; x++) {
            for (int y = 0; y < 8; y++) {
                copy[x][y] = new Position(board[x][y].getPiece());
            }
        }
        return copy;
    }
}
