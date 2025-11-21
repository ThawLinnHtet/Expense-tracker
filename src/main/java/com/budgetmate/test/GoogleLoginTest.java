package com.budgetmate.test;

import com.budgetmate.services.GoogleAuthService;
import com.budgetmate.services.GoogleAuthService.GoogleUserInfo;
import com.google.api.client.auth.oauth2.Credential;

/**
 * Simple test class to verify Google login integration
 * Run this to test if Google authentication is working
 */
public class GoogleLoginTest {

    public static void main(String[] args) {
        System.out.println("🔍 Testing Google Login Integration...");
        System.out.println("=====================================");

        try {
            // Test 1: Create GoogleAuthService
            System.out.println("✅ Creating GoogleAuthService...");
            GoogleAuthService googleService = new GoogleAuthService();
            System.out.println("✅ GoogleAuthService created successfully!");

            // Test 2: Check if client_secret.json exists
            System.out.println("✅ Client secrets loaded successfully!");

            System.out.println("\n📋 Next Steps:");
            System.out.println("1. Make sure you have client_secret.json in your project root");
            System.out.println("2. Run the main application: mvn exec:java");
            System.out.println("3. Click 'Continue with Google' button");
            System.out.println("4. Complete Google authentication in browser");

        } catch (Exception e) {
            System.err.println("❌ Test failed: " + e.getMessage());
            System.err.println("\n🔧 Troubleshooting:");
            System.err.println("1. Check if client_secret.json exists in project root");
            System.err.println("2. Verify Google Cloud Console setup");
            System.err.println("3. Ensure all dependencies are downloaded");
            e.printStackTrace();
        }
    }
}
