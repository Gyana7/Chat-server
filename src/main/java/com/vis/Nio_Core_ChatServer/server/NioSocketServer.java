package com.vis.Nio_Core_ChatServer.server;

import com.vis.Nio_Core_ChatServer.connection.ConnectionManager;
import com.vis.Nio_Core_ChatServer.dto.ServerResponse;
import com.vis.Nio_Core_ChatServer.service.RequestProcessor;
import com.vis.Nio_Core_ChatServer.thread.ServerStartThread;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.*;
import java.util.Iterator;
import java.util.Set;

@Component
public class NioSocketServer {

    private static final int Port = 7171;
    private ServerSocketChannel serverSocketChannel;
    private Selector selector;
    private final ObjectMapper _objectMapper = new ObjectMapper();

    @Autowired
    private RequestProcessor _requestProcessor;

    public ServerSocketChannel createNioServerEngine()throws IOException{
        serverSocketChannel = ServerSocketChannel.open();
        serverSocketChannel.bind(new InetSocketAddress(Port));
        //configureBlocking(single Thread handle Multiple request at same time)
        serverSocketChannel.configureBlocking(false);
        return serverSocketChannel;
    }



    // start another Thread to run startServerEngine ()
    @PostConstruct
    public void startThread(){
        ServerStartThread serverThread = new ServerStartThread(this);
        serverThread.start();
    }


    public void startServerEngine()throws IOException{

        // createNioServerEngine() method
        ServerSocketChannel serverSocketChannel = createNioServerEngine();
        // create selector
         selector = Selector.open();
        // register socketServerChannel to selector for watching new coonection for new webstub client
        serverSocketChannel.register(selector, SelectionKey.OP_ACCEPT);

        while (true){
            //wait (block) until atleast one connection is not come
            int select = selector.select();
            // give all channel which are completly ready
            Set<SelectionKey> selectedKeys= selector.selectedKeys();
            Iterator<SelectionKey>iterator = selectedKeys.iterator();

            while(iterator.hasNext()){
                SelectionKey nextKey = iterator.next();
                iterator.remove();

                if(nextKey.isAcceptable()){
                    acceptConnection();
                }

                if(nextKey.isReadable()){
                    readData(nextKey);
                }
            }

        }


    }


    // create a method for accept client in ServerSocketchannel
    public void acceptConnection()throws IOException{
        // connected new client in nio core server
        SocketChannel newClientChannel = serverSocketChannel.accept();
        newClientChannel.configureBlocking(false);
        // register new clientchannel in selctor for any read event
        newClientChannel.register(selector,SelectionKey.OP_READ);

    }

    public void readData(SelectionKey key)throws IOException{

        System.out.println("read event triggered");

        SelectableChannel selectablechannel = key.channel();
        SocketChannel channel = (SocketChannel) selectablechannel;
        // create buffer memory for read data from client and store into Buffer
        ByteBuffer buffer = ByteBuffer.allocate(2048);
       try{
           int readBytes = channel.read(buffer);
           System.out.println("BYTES READ:"+ readBytes);

           if(readBytes == -1){

               // remove offline user socketchhanel from UserConnectionmap
               ConnectionManager.removeChannel(channel);

               // remove this specific client channel from selector
               // stop selector to monitoring this clientChannel
            key.cancel();

               // close the Specific clientchannel connection
               // AND send FIN PACKET (FINISH) TO CLIENT
               // (OS) Operating System send the Fin packet
            channel.close();
            return;

           }

           if(readBytes == 0){
               return;
           }

           if(readBytes > 0){
                buffer.flip();
           }
           int remaining = buffer.remaining();
           byte[] byteData = new byte[remaining];
           buffer.get(byteData);

           String responseMessage = new String (byteData).trim();

           // call Request Processor
           ServerResponse serverResponse = _requestProcessor.processRequest(responseMessage,channel);



           // convert Response object to JSON
           String serverResponseJson = _objectMapper.writeValueAsString(serverResponse) + "\n";

           byte[] responseBytes = serverResponseJson.getBytes();
           // wrap responseBytes[] the Bytebuffer for writting the message to client
           ByteBuffer responsebuffer = ByteBuffer.wrap(responseBytes);
           while(responsebuffer.hasRemaining()){
               // message sent to back webstub
               channel.write(responsebuffer);
           }
           System.out.println("Sending response to WebStub: " + serverResponseJson);



       } catch (IOException e) {
           System.out.println("client disconnected:"+e.getMessage());
           try {
               key.cancel();
               channel.close();
           } catch (IOException ex) {
               ex.printStackTrace();
           }


       } catch (Exception e) {
           e.printStackTrace();
       }




       }
    }


