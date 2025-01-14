package test;

import test.RequestParser.RequestInfo;


public class MyHTTPServer extends Thread implements HTTPServer{
    private int port;
    private int nThreads;

    public MyHTTPServer(int port,int nThreads){
        this.port = port;
        this.nThreads = nThreads;
    }

    public void addServlet(String httpCommanmd, String uri, Servlet s){
    }

    public void removeServlet(String httpCommanmd, String uri){
    }

    public void run(){
    }

    public void close(){
    }

}
