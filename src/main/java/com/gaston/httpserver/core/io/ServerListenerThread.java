package com.gaston.httpserver.core.io;

import com.gaston.httpserver.http.core.io.WebRootHandler;
import com.gaston.httpserver.http.core.io.WebRootNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ServerListenerThread  extends Thread{
    public final static Logger LOGGER =  LoggerFactory.getLogger(ServerListenerThread.class);

    private final ServerSocket serverSocket;
    private final WebRootHandler webRootHandler;
    public ServerListenerThread(int port , String webroot) throws IOException, WebRootNotFoundException {
        this.serverSocket = new ServerSocket(port);
        this.webRootHandler = new WebRootHandler(webroot);
    }

    public WebRootHandler getWebRootHandler() {
        return webRootHandler;
    }

    @Override
    public void run() {
        try {
            while (serverSocket.isBound() && !serverSocket.isClosed()) {
                Socket socket = serverSocket.accept();
                LOGGER.info("Connection Processing Finished:" + socket.getInetAddress());
                HttpConnectionWorkerThread workerThread = new HttpConnectionWorkerThread(socket, this.getWebRootHandler());
                workerThread.start();

            }

        } catch (IOException e) {
            LOGGER.error("Problem with setting socket:", e);
        }finally {
            if(serverSocket!=null){
                try {
                    serverSocket.close();
                } catch (IOException e) {
                }
            }
        }
    }

}