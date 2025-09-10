package com.example.tictactoe;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;

import java.util.HashMap;
import java.util.Map;

public class GameHandler extends SimpleChannelInboundHandler<String> {

    private static final ObjectMapper mapper = new ObjectMapper();

    // 简单房间管理（每两个玩家一局）
    private static final GameState gameState = new GameState();

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, String msg) throws Exception {
        // 解析 JSON 消息
        Map<String, Object> request = mapper.readValue(msg, HashMap.class);
        String action = (String) request.get("action");

        Map<String, Object> response = new HashMap<>();
        switch (action) {
            case "join":
                Player player = gameState.addPlayer(ctx);
                response.put("status", "joined");
                response.put("symbol", player.getSymbol());
                break;
            case "move":
                int row = (int) request.get("row");
                int col = (int) request.get("col");
                Player p = gameState.getPlayer(ctx);
                boolean valid = gameState.makeMove(p, row, col);
                response.put("status", valid ? "ok" : "invalid");
                if (gameState.isGameOver()) {
                    response.put("winner", gameState.getWinnerSymbol());
                }
                break;
            default:
                response.put("status", "unknown action");
        }

        ctx.writeAndFlush(mapper.writeValueAsString(response));
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) throws Exception {
        gameState.removePlayer(ctx);
        super.channelInactive(ctx);
    }
}
