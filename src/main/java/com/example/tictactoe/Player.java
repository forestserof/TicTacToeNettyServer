package com.example.tictactoe;

import io.netty.channel.ChannelHandlerContext;

public class Player {
    private final ChannelHandlerContext ctx;
    private final String symbol;

    public Player(ChannelHandlerContext ctx, String symbol) {
        this.ctx = ctx;
        this.symbol = symbol;
    }

    public ChannelHandlerContext getCtx() {
        return ctx;
    }

    public String getSymbol() {
        return symbol;
    }
}
