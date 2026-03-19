package com.sky.websocket;

import org.springframework.stereotype.Component;

import javax.websocket.OnClose;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * WebSocket服务
 *
 * 测试群聊
 */
@Component
@ServerEndpoint("/ws2/{sid}")
public class ChatWebSocketServer {

    //存放会话对象
    private static Map<String, Session> sessionMap = new HashMap();

    /**
     * 连接建立成功调用的方法
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("sid") String sid) {
        System.out.println("***************** 用户加入： 客户端：" + sid + "建立连接");
        sessionMap.put(sid, session);


        // 发回到群里：qa
        sendToAllClient("<div class='onOpen'>*****************用户 <b>" + sid + "</b> 连接成功， 加入了聊天室~~~ *****************</div>");
    }


    /**
     * 连接关闭调用的方法
     *
     * @param sid
     */
    @OnClose
    public void onClose(@PathParam("sid") String sid) {
        System.out.println("***************** 用户退出：连接断开:" + sid);
        sessionMap.remove(sid);


        // 发回到群里：qa
        sendToAllClient("<div class='onClose'>*****************用户退出 <b>" + sid + "</b> 离开了聊天室~~~ *****************</div>");
    }


    /**
     * 收到客户端消息后调用的方法
     *
     * @param message 客户端发送过来的消息
     */
    @OnMessage
    public void onMessage(String message, @PathParam("sid") String sid) {
        System.out.println("收到来自客户端：" + sid + "的信息:" + message);

        // 发回到群里：  qa
        sendToAllClient("<b>" + sid + "</b>: " + message);
    }

    /**
     * 群发
     *
     * @param message
     */
    public void sendToAllClient(String message) {
        Collection<Session> sessions = sessionMap.values();
        for (Session session : sessions) {
            try {
                //服务器向客户端发送消息
                session.getBasicRemote().sendText(message);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

}
