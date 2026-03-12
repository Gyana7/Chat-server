package com.vis.Nio_Core_ChatServer.thread;

import com.vis.Nio_Core_ChatServer.server.NioSocketServer;
import org.springframework.beans.factory.annotation.Autowired;

public class ServerStartThread extends Thread{

    private final NioSocketServer _nioserver;

    public ServerStartThread(NioSocketServer _nioserver) {
        this._nioserver = _nioserver;
    }

    @Override
    public void run(){
        try{
            _nioserver.startServerEngine();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
