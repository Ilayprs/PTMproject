package test;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class RequestParser {

    public static RequestInfo parseRequest(BufferedReader reader) throws IOException { 
        String line = reader.readLine();
        if (line == null && line.isEmpty()) throw new IOException("Empty request");

        String[] requestParts = line.split(" ");
        if (requestParts.length < 2) throw new IOException("Invalid request format");

        String httpCommand = requestParts[0], uri = requestParts[1];
        String[] uriParts = uri.split("\\?"), uriSegments = uriParts[0].substring(1).split("/");
        Map<String, String> parameters = new HashMap<>();

        if (uriParts.length > 1)
            for (String pair : uriParts[1].split("&")) {
                String[] keyValue = pair.split("=", 2);
                parameters.put(keyValue[0], keyValue.length > 1 ? keyValue[1] : "");
            }

        int contentLength = 0;
        String headerLine;
        while ((headerLine = reader.readLine()) != null && !headerLine.isEmpty())
            if (headerLine.toLowerCase().startsWith("content-length:"))
                contentLength = Integer.parseInt(headerLine.split(":")[1].trim());

        StringBuilder bodyBuilder = new StringBuilder();
        String filename = null, bodyLine;
        while (reader.ready() && (bodyLine = reader.readLine()) != null)
            if (bodyLine.contains("=")) filename = bodyLine.split("=", 2)[1];
            else bodyBuilder.append(bodyLine).append("\n");

        if (filename != null) parameters.put("filename", filename);
        byte[] content = bodyBuilder.toString().trim().getBytes();

        // Ensure content ends with a newline (byte 10)
        if (content.length == 0 || content[content.length - 1] != 10) {
            byte[] newContent = Arrays.copyOf(content, content.length + 1);
            newContent[content.length] = 10;
            content = newContent;
        }

        return new RequestInfo(httpCommand, uri, uriSegments, parameters, content);
    }
	    public static class RequestInfo {
        private final String httpCommand;
        private final String uri;
        private final String[] uriSegments;
        private final Map<String, String> parameters;
        private final byte[] content;

        public RequestInfo(String httpCommand, String uri, String[] uriSegments, Map<String, String> parameters, byte[] content) {
            this.httpCommand = httpCommand;
            this.uri = uri;
            this.uriSegments = uriSegments;
            this.parameters = parameters;
            this.content = content;
        }

        public String getHttpCommand() {
            return httpCommand;
        }

        public String getUri() {
            return uri;
        }

        public String[] getUriSegments() {
            return uriSegments;
        }

        public Map<String, String> getParameters() {
            return parameters;
        }

        public byte[] getContent() {
            return content;
        }
    }
}
