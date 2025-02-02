package test;

import test.RequestParser.RequestInfo;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MyHTTPServer extends Thread implements HTTPServer {

    int port;
    boolean stop;

    HashMap<String, Servlet> getServletUris;
    HashMap<String, Servlet> postServletUris;
    HashMap<String, Servlet> deleteServletUris;

    ExecutorService tp;

    public MyHTTPServer(int port, int nThreads) {
        this.port = port;
        this.stop = false;
        this.deleteServletUris = new HashMap<>();
        this.getServletUris = new HashMap<>();
        this.postServletUris = new HashMap<>();
        tp = Executors.newFixedThreadPool(nThreads);
    }

    public void addServlet(String httpCommand, String uri, Servlet s) {
        if (httpCommand.equals("GET")) {
            getServletUris.put(uri, s);
        }
        if (httpCommand.equals("POST")) {
            postServletUris.put(uri, s);
        }
        if (httpCommand.equals("DELETE")) {
            deleteServletUris.put(uri, s);
        }
    }

    public void removeServlet(String httpCommand, String uri) {
        if (httpCommand.equals("GET")) {
            getServletUris.remove(uri);
        }
        if (httpCommand.equals("POST")) {
            postServletUris.remove(uri);
        }
        if (httpCommand.equals("DELETE")) {
            deleteServletUris.remove(uri);
        }
    }

    public void run() {
        try (ServerSocket server = new ServerSocket(port)) {
            server.setSoTimeout(1000);
            while (!stop) {
                try {
                    Socket client = server.accept();
                    tp.execute(() -> handleClient(client));
                } catch (SocketTimeoutException ste) {
                    continue;
                }
            }
        } catch (Exception e) {
            e.printStackTrace(); // Log server errors
        }
    }

    private void handleClient(Socket client) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
             OutputStream out = client.getOutputStream()) {

            // Parse the HTTP request
            RequestParser.RequestInfo ri = RequestParser.parseRequest(in);
            String command = ri.getHttpCommand();
            String uri = ri.getUri();

            // Match the appropriate servlet based on HTTP method and URI
            Servlet s = getServlet(command, uri);

            if (s != null) {
                // Create response stream
                ByteArrayOutputStream responseStream = new ByteArrayOutputStream();
                s.handle(ri, responseStream);

                // Convert response to byte array
                String responseBody = responseStream.toString("UTF-8");
                byte[] responseBodyBytes = responseBody.getBytes("UTF-8");

                // Proper Content-Length calculation
                String response = "HTTP/1.1 200 OK\r\n" +
                        "Content-Type: text/html; charset=UTF-8\r\n" +
                        "Content-Length: " + responseBodyBytes.length + "\r\n" +
                        "\r\n" +
                        responseBody;

                out.write(response.getBytes("UTF-8"));
            } else {
                // Servlet not found, return 404 response
                String notFoundResponse = "HTTP/1.1 404 Not Found\r\n" +
                        "Content-Type: text/html; charset=UTF-8\r\n" +
                        "Content-Length: 13\r\n" +
                        "\r\n" +
                        "404 Not Found";

                out.write(notFoundResponse.getBytes("UTF-8"));
            }
        } catch (IOException e) {
            e.printStackTrace();  // Log client handling errors
        }
    }

    public void close() {
        stop = true;
        tp.shutdown();
    }

    private Servlet getServlet(String httpCommand, String uri) {
        // Remove query parameters from URI
        int questionMarkIndex = uri.indexOf('?');
        if (questionMarkIndex != -1) {
            uri = uri.substring(0, questionMarkIndex);
        }

        // Return servlet based on HTTP method and URI
        if (httpCommand.equals("GET")) {
            return getServletUris.get(uri);
        }
        if (httpCommand.equals("POST")) {
            return postServletUris.get(uri);
        }
        if (httpCommand.equals("DELETE")) {
            return deleteServletUris.get(uri);
        }
        return null;
    }
}