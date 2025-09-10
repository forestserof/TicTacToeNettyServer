package com.example.tictactoe;

import io.netty.channel.ChannelHandlerContext;

import java.util.ArrayList;
import java.util.List;

public class GameState {
    private final String[][] board = new String[3][3];
    private final List<Player> players = new ArrayList<>();
    private boolean xTurn = true;
    private String winner = null;

    public synchronized Player addPlayer(ChannelHandlerContext ctx) {
        String symbol = players.isEmpty() ? "X" : "O";
        Player player = new Player(ctx, symbol);
        players.add(player);
        return player;
    }

    public synchronized Player getPlayer(ChannelHandlerContext ctx) {
        return players.stream().filter(p -> p.getCtx() == ctx).findFirst().orElse(null);
    }

    public synchronized void removePlayer(ChannelHandlerContext ctx) {
        players.removeIf(p -> p.getCtx() == ctx);
    }

    public synchronized boolean makeMove(Player player, int row, int col) {
        if (winner != null) return false;
        if (row < 0 || row >= 3 || col < 0 || col >= 3) return false;
        if (!board[row][col].isEmpty()) return false;
        if ((xTurn && !player.getSymbol().equals("X")) || (!xTurn && !player.getSymbol().equals("O")))
            return false;

        board[row][col] = player.getSymbol();
        xTurn = !xTurn;
        checkWinner();
        return true;
    }

    private void checkWinner() {
        // 横、竖、斜
        for (int i = 0; i < 3; i++) {
            if (board[i][0].equals(board[i][1]) && board[i][1].equals(board[i][2]) && !board[i][0].isEmpty())
                winner = board[i][0];
            if (board[0][i].equals(board[1][i]) && board[1][i].equals(board[2][i]) && !board[0][i].isEmpty())
                winner = board[0][i];
        }
        if (board[0][0].equals(board[1][1]) && board[1][1].equals(board[2][2]) && !board[0][0].isEmpty())
            winner = board[0][0];
        if (board[0][2].equals(board[1][1]) && board[1][1].equals(board[2][0]) && !board[0][2].isEmpty())
            winner = board[0][2];
    }

    public boolean isGameOver() {
        return winner != null;
    }

    public String getWinnerSymbol() {
        return winner;
    }
}
