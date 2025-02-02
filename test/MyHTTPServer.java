package test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Map;

import test.RequestParser.RequestInfo;


public class MyHTTPServer extends Thread implements HTTPServer{
    private int port;
    private int nThreads;
    private Map<String, Map<String, Servlet>> servlets;//httpCommand, uri, servlet

    public MyHTTPServer(int port,int nThreads){
        this.port = port;
        this.nThreads = nThreads;
        servlets = new HashMap<>();
    }

    public void addServlet(String httpCommanmd, String uri, Servlet s){
        for(String command : servlets.keySet()){
            if(command.equals(httpCommanmd)){
                servlets.get(command).put(uri, s);
                return;
            }
            else{
                Map<String, Servlet> map = new HashMap<>();
                map.put(uri, s);
                servlets.put(httpCommanmd, map);
            }
        }
    }

    public void removeServlet(String httpCommanmd, String uri){
        servlets.get(httpCommanmd).remove(httpCommanmd, uri);
    }

    public void run(){
        try(ServerSocket serverSocket = new ServerSocket(port)){
            Thread[] threads = new Thread[nThreads];
            for(int i = 0; i < nThreads; i++){
                
                
                threads[i].start();
            }
                
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    public void close(){
        
    }

}
