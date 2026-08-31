package dev.plantillalogin.application.port;

public interface EmailSender {
    void sendVerification(String email, String displayName, String link);
    void sendPasswordReset(String email, String displayName, String link);
}

