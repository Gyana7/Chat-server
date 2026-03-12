package com.vis.Nio_Core_ChatServer.connection;

import java.nio.channels.SocketChannel;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ConnectionManager {

    // store all online user

    public  static final Map<String, SocketChannel>userChannlMap = new ConcurrentHashMap<>();

    // add Online user
    public static void addUser(String username ,SocketChannel channel){
        userChannlMap.put(username,channel);
    }
    // get the Socketchannel from map
    public static SocketChannel getSocketchannel(String username){
        SocketChannel channel = userChannlMap.get(username);
        return channel;
    }

    // remove user from Userchannel map
    public static void removeUser(String username){
        SocketChannel remove = userChannlMap.remove(username);
    }

    public static void removeChannel(SocketChannel channel){

        userChannlMap.entrySet().removeIf(entry ->
                entry.getValue().equals(channel)
        );

        System.out.println("User disconnected: " + channel);
    }
}
