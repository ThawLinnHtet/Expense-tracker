package com.budgetmate.services;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;
import java.io.InputStream;
import java.io.IOException;

public class EmailService {

    private final Properties emailConfig;
    private final String smtpHost;
    private final String smtpPort;
    private final String emailUsername;
    private final String emailPassword;
    private final String fromName;
    private final String emailSubject;
    private final boolean fallbackConsoleEnabled;

    public EmailService() {
        emailConfig = loadEmailConfiguration();
        smtpHost = emailConfig.getProperty("smtp.host", "smtp.gmail.com");
        smtpPort = emailConfig.getProperty("smtp.port", "587");
        emailUsername = emailConfig.getProperty("email.username", "");
        emailPassword = emailConfig.getProperty("email.password", "");
        fromName = emailConfig.getProperty("email.from.name", "BudgetMate");
        emailSubject = emailConfig.getProperty("email.subject", "BudgetMate - Email Verification Code");
        fallbackConsoleEnabled = Boolean.parseBoolean(emailConfig.getProperty("fallback.console.enabled", "true"));
    }

    private Properties loadEmailConfiguration() {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("email.properties")) {
            if (input != null) {
                props.load(input);
                System.out.println("📧 Email configuration loaded successfully");
            } else {
                System.err.println("⚠️ email.properties not found, using default configuration");
            }
        } catch (IOException e) {
            System.err.println("❌ Error loading email configuration: " + e.getMessage());
        }
        return props;
    }

    /**
     * Sends OTP verification email to the user
     */
    public boolean sendOTPEmail(String recipientEmail, String otpCode) {
        // Check if email is configured
        if (emailUsername.isEmpty() || emailPassword.isEmpty()) {
            System.err.println("⚠️ Email not configured. Please update email.properties with your credentials.");
            if (fallbackConsoleEnabled) {
                System.out.println("🔧 Development fallback - OTP code: " + otpCode);
            }
            return false;
        }

        try {
            // Set up email properties
            Properties properties = new Properties();
            properties.put("mail.smtp.auth", "true");
            properties.put("mail.smtp.starttls.enable", "true");
            properties.put("mail.smtp.host", smtpHost);
            properties.put("mail.smtp.port", smtpPort);
            properties.put("mail.smtp.ssl.trust", smtpHost);

            // Create session with authentication
            Session session = Session.getInstance(properties, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(emailUsername, emailPassword);
                }
            });

            // Create email message
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(emailUsername, fromName));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject(emailSubject);

            // Create HTML email content
            String emailContent = createOTPEmailContent(otpCode);
            message.setContent(emailContent, "text/html; charset=utf-8");

            // Send the email
            Transport.send(message);

            System.out.println("✅ OTP email sent successfully to: " + recipientEmail);
            return true;

        } catch (Exception e) {
            System.err.println("❌ Failed to send OTP email: " + e.getMessage());
            if (fallbackConsoleEnabled) {
                System.out.println("🔧 Development fallback - OTP code: " + otpCode);
            }
            return false;
        }
    }

    /**
     * Creates HTML content for the OTP email
     */
    private String createOTPEmailContent(String otpCode) {
        return "<!DOCTYPE html>" +
                "<html lang='en'>" +
                "<head>" +
                "    <meta charset='UTF-8'>" +
                "    <meta name='viewport' content='width=device-width, initial-scale=1.0'>" +
                "    <title>Email Verification</title>" +
                "    <style>" +
                "        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; margin: 0; padding: 0; background-color: #f5f5f5; }"
                +
                "        .container { max-width: 600px; margin: 0 auto; background-color: #ffffff; padding: 40px; border-radius: 10px; margin-top: 20px; box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1); }"
                +
                "        .header { text-align: center; margin-bottom: 30px; }" +
                "        .logo { font-size: 28px; font-weight: bold; color: #2c3e50; margin-bottom: 10px; }" +
                "        .title { font-size: 24px; color: #34495e; margin-bottom: 20px; }" +
                "        .message { font-size: 16px; color: #555; line-height: 1.6; margin-bottom: 30px; }" +
                "        .otp-container { background-color: #f8f9fa; border: 2px dashed #dee2e6; border-radius: 8px; padding: 20px; text-align: center; margin: 30px 0; }"
                +
                "        .otp-code { font-size: 32px; font-weight: bold; color: #2c3e50; letter-spacing: 8px; font-family: 'Courier New', monospace; }"
                +
                "        .otp-label { font-size: 14px; color: #6c757d; margin-bottom: 10px; }" +
                "        .warning { background-color: #fff3cd; border: 1px solid #ffeaa7; border-radius: 6px; padding: 15px; margin: 20px 0; }"
                +
                "        .warning-text { color: #856404; font-size: 14px; margin: 0; }" +
                "        .footer { margin-top: 40px; padding-top: 20px; border-top: 1px solid #dee2e6; text-align: center; }"
                +
                "        .footer-text { font-size: 12px; color: #6c757d; }" +
                "    </style>" +
                "</head>" +
                "<body>" +
                "    <div class='container'>" +
                "        <div class='header'>" +
                "            <div class='logo'>🏠 BudgetMate</div>" +
                "            <h1 class='title'>Email Verification</h1>" +
                "        </div>" +
                "        <div class='message'>" +
                "            <p>Hello,</p>" +
                "            <p>You requested to change your email address on BudgetMate. To complete this process, please use the verification code below:</p>"
                +
                "        </div>" +
                "        <div class='otp-container'>" +
                "            <div class='otp-label'>Your Verification Code</div>" +
                "            <div class='otp-code'>" + otpCode + "</div>" +
                "        </div>" +
                "        <div class='warning'>" +
                "            <p class='warning-text'>" +
                "                <strong>Important:</strong> This code will expire in 10 minutes. " +
                "                If you didn't request this change, please ignore this email." +
                "            </p>" +
                "        </div>" +
                "        <div class='message'>" +
                "            <p>Enter this code in the BudgetMate application to verify your email address and complete the change.</p>"
                +
                "            <p>Thank you for using BudgetMate!</p>" +
                "        </div>" +
                "        <div class='footer'>" +
                "            <p class='footer-text'>" +
                "                This email was sent by BudgetMate. If you have any questions, please contact our support team."
                +
                "            </p>" +
                "        </div>" +
                "    </div>" +
                "</body>" +
                "</html>";
    }

    /**
     * Test method to verify email configuration
     */
    public boolean testEmailConnection() {
        if (emailUsername.isEmpty() || emailPassword.isEmpty()) {
            System.err.println("⚠️ Email credentials not configured");
            return false;
        }

        try {
            Properties properties = new Properties();
            properties.put("mail.smtp.auth", "true");
            properties.put("mail.smtp.starttls.enable", "true");
            properties.put("mail.smtp.host", smtpHost);
            properties.put("mail.smtp.port", smtpPort);
            properties.put("mail.smtp.ssl.trust", smtpHost);

            Session session = Session.getInstance(properties, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(emailUsername, emailPassword);
                }
            });

            // Test connection
            Transport transport = session.getTransport("smtp");
            transport.connect();
            transport.close();

            System.out.println("✅ Email connection test successful");
            return true;
        } catch (Exception e) {
            System.err.println("❌ Email connection test failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Check if email service is properly configured
     */
    public boolean isConfigured() {
        return !emailUsername.isEmpty() && !emailPassword.isEmpty();
    }
}
