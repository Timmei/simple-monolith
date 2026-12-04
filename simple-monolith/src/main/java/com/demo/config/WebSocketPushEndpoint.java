package com.demo.config;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@ServerEndpoint("/ws/push/{userId}")
@Component
public class WebSocketPushEndpoint {

    // key: userId, value: 该用户所有在线session
    private static final Map<Long, Session> ONLINE_SESSIONS = new ConcurrentHashMap<>();

    @OnOpen
    public void onOpen(Session session, @PathParam("userId") Long userId) {
        ONLINE_SESSIONS.put(userId, session);
        System.out.println("用户" + userId + "建立ws连接");
    }

    @OnClose
    public void onClose(@PathParam("userId") Long userId) {
        ONLINE_SESSIONS.remove(userId);
        System.out.println("用户" + userId + "断开ws");
    }

    @OnMessage
    public void onMessage(String msg, Session session) {
        // 本项目不需要前端发消息过来，可以空着
    }

    /**
     * 给指定用户推送消息（给支付模块调用）
     */
    public static void sendToUser(Long userId, String jsonMsg) {
        Session session = ONLINE_SESSIONS.get(userId);
        if (session != null && session.isOpen()) {
            try {
                session.getBasicRemote().sendText(jsonMsg);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
