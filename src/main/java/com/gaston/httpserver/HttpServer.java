package com.gaston.httpserver;

import com.gaston.httpserver.config.Configuration;
import com.gaston.httpserver.config.ConfigurationManager;
import com.gaston.httpserver.core.io.ServerListenerThread;
import com.gaston.httpserver.http.core.io.WebRootNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;

// Driver class for my http server
public class HttpServer {
    public final static Logger LOGGER =  LoggerFactory.getLogger(HttpServer.class);
    public static void main(String[] args) throws WebRootNotFoundException {

        if (args.length != 1) {
            LOGGER.error("No configuration file provided.");
            LOGGER.error("Syntax:  java -jar simplehttpserver-1.0-SNAPSHOT.jar  <config.json>");
            return;
        }

        LOGGER.info("Server starting...");

        ConfigurationManager.getInstance().loadConfigurationFile(args[0]);
        Configuration conf = ConfigurationManager.getInstance().getCurrentConfiguration();

        LOGGER.info("Using Port: " + conf.getPort());
        LOGGER.info("Using WebRoot: " + conf.getWebroot());

        try {
            String webroot = new File(conf.getWebroot()).getAbsolutePath();
            ServerListenerThread serverListenerThread = new ServerListenerThread(conf.getPort(), webroot);
            serverListenerThread.start();
        } catch (IOException e) {
            LOGGER.error("The port is already in use", e);
            return;
        }


    }
}
