package test;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class RequestParser {

    public static RequestInfo parseRequest(BufferedReader reader) throws IOException { 
        String line = reader.readLine();
        if (line == null) {
            return null;
        }

        String httpCommand = line.split(" ")[0];
        String uri = line.split(" ")[1];

        String[] uriSegments = new String[2];
        uriSegments[0] = uri.split("/")[1]; // "api"
        uriSegments[1] = uri.split("/")[2].split("\\?")[0]; // "resource"

        Map<String, String> parameters = new HashMap<>();
        parameters.put(uri.split("\\?")[1].split("&")[0].split("=")[0] , uri.split("\\?")[1].split("&")[0].split("=")[1]);// id=123
        parameters.put(uri.split("\\?")[1].split("&")[1].split("=")[0] , uri.split("\\?")[1].split("&")[1].split("=")[1]);// name=test

        return new RequestInfo(httpCommand, uri, uriSegments, parameters, null);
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
