package com.budgetmate.services;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.HttpResponse;
import com.google.api.client.http.GenericUrl;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.List;
import java.net.ServerSocket;

public class GoogleAuthService {
    private static final String APPLICATION_NAME = "BudgetMate";
    private static final JsonFactory JSON_FACTORY = JacksonFactory.getDefaultInstance();
    private static final List<String> SCOPES = Arrays.asList(
            "https://www.googleapis.com/auth/userinfo.profile",
            "https://www.googleapis.com/auth/userinfo.email");

    private final NetHttpTransport HTTP_TRANSPORT;
    private final GoogleClientSecrets clientSecrets;

    public GoogleAuthService() throws GeneralSecurityException, IOException {
        // Create HTTP transport with timeout settings
        HTTP_TRANSPORT = GoogleNetHttpTransport.newTrustedTransport();
        clientSecrets = loadClientSecrets();
    }

    private GoogleClientSecrets loadClientSecrets() throws IOException {
        // Try multiple possible locations for client_secret.json
        String[] possiblePaths = {
                "client_secret.json", // Current directory
                "../client_secret.json", // Parent directory
                "budgetmate/client_secret.json", // From project root
                System.getProperty("user.dir") + "/client_secret.json" // Absolute path
        };

        for (String path : possiblePaths) {
            try (FileInputStream in = new FileInputStream(path)) {
                System.out.println("✅ Found client_secret.json at: " + path);
                return GoogleClientSecrets.load(JSON_FACTORY, new InputStreamReader(in));
            } catch (IOException e) {
                System.out.println("❌ Not found at: " + path);
                continue;
            }
        }

        throw new IOException("client_secret.json not found. Please ensure it's in the project root directory.");
    }

    private int findAvailablePort() {
        // Try to find an available port starting from 8889
        for (int port = 8889; port <= 8999; port++) {
            try (ServerSocket socket = new ServerSocket(port)) {
                return port;
            } catch (IOException e) {
                // Port is in use, try next one
                continue;
            }
        }
        return -1; // Use automatic port selection if no specific port is available
    }

    public Credential authenticate() throws IOException {
        try {
            GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                    HTTP_TRANSPORT, JSON_FACTORY, clientSecrets, SCOPES)
                    .setAccessType("offline")
                    .build();

            // Find an available port
            int availablePort = findAvailablePort();
            System.out.println("🔌 Using port: " + (availablePort == -1 ? "automatic" : availablePort));

            // Configure receiver with available port
            LocalServerReceiver receiver = new LocalServerReceiver.Builder()
                    .setPort(availablePort)
                    .setCallbackPath("/Callback")
                    .build();

            return new AuthorizationCodeInstalledApp(flow, receiver).authorize("user");

        } catch (IOException e) {
            String errorMessage = e.getMessage();
            if (errorMessage != null) {
                if (errorMessage.contains("Connection timed out")) {
                    throw new IOException(
                            "Connection to Google servers timed out. Please check your internet connection and try again.",
                            e);
                } else if (errorMessage.contains("Address already in use")) {
                    throw new IOException("Port conflict resolved with automatic port selection. Please try again.", e);
                } else if (errorMessage.contains("UnknownHostException")) {
                    throw new IOException("Cannot reach Google servers. Please check your internet connection.", e);
                }
            }
            throw new IOException("Google authentication failed: " + errorMessage, e);
        }
    }

    public GoogleUserInfo getUserInfo(Credential credential) throws IOException {
        try {
            // Use Google's userinfo endpoint instead of People API
            GenericUrl url = new GenericUrl("https://www.googleapis.com/oauth2/v2/userinfo");
            HttpRequest request = HTTP_TRANSPORT.createRequestFactory(credential).buildGetRequest(url);

            // Set timeout settings for the request
            request.setConnectTimeout(30000); // 30 seconds
            request.setReadTimeout(30000); // 30 seconds

            HttpResponse response = request.execute();
            String userInfoJson = response.parseAsString();

            String email = extractFromJson(userInfoJson, "email");
            String name = extractFromJson(userInfoJson, "name");
            String picture = extractFromJson(userInfoJson, "picture");
            String googleId = extractFromJson(userInfoJson, "id");

            return new GoogleUserInfo(email, name, picture, googleId);

        } catch (IOException e) {
            if (e.getMessage().contains("Connection timed out")) {
                throw new IOException("Timed out while fetching user information. Please try again.", e);
            } else {
                throw new IOException("Failed to get user information: " + e.getMessage(), e);
            }
        }
    }

    private String extractFromJson(String json, String field) {
        // Improved JSON parsing with better error handling
        try {
            // Look for the field in the JSON
            String searchPattern = "\"" + field + "\":";
            int startIndex = json.indexOf(searchPattern);

            if (startIndex == -1) {
                return "";
            }

            startIndex += searchPattern.length();

            // Skip whitespace
            while (startIndex < json.length() && Character.isWhitespace(json.charAt(startIndex))) {
                startIndex++;
            }

            // Check if the value is a string (starts with quote)
            if (startIndex < json.length() && json.charAt(startIndex) == '"') {
                startIndex++; // Skip opening quote
                int endIndex = json.indexOf("\"", startIndex);
                if (endIndex != -1) {
                    return json.substring(startIndex, endIndex);
                }
            } else {
                // Handle non-string values (like numbers)
                int endIndex = startIndex;
                while (endIndex < json.length() &&
                        (Character.isDigit(json.charAt(endIndex)) ||
                                json.charAt(endIndex) == '.' ||
                                json.charAt(endIndex) == '-')) {
                    endIndex++;
                }
                if (endIndex > startIndex) {
                    return json.substring(startIndex, endIndex);
                }
            }

            return "";

        } catch (Exception e) {
            return "";
        }
    }

    // Simple class to hold user information
    public static class GoogleUserInfo {
        private final String email;
        private final String name;
        private final String pictureUrl;
        private final String googleId; // Added Google ID field

        public GoogleUserInfo(String email, String name, String pictureUrl, String googleId) {
            this.email = email;
            this.name = name;
            this.pictureUrl = pictureUrl;
            this.googleId = googleId; // Initialize Google ID
        }

        public String getEmail() {
            return email;
        }

        public String getName() {
            return name;
        }

        public String getPictureUrl() {
            return pictureUrl;
        }

        public String getGoogleId() { // Added getter for Google ID
            return googleId;
        }
    }
}
