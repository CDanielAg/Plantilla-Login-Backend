package dev.plantillalogin.infrastructure;

import dev.plantillalogin.application.port.EmailSender;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
class SmtpEmailSender implements EmailSender {
    private final JavaMailSender sender;
    private final String from;
    SmtpEmailSender(JavaMailSender sender,@Value("${app.email-from}") String from){this.sender=sender;this.from=from;}
    public void sendVerification(String email,String name,String link){send(email,"Verifica tu correo","Hola "+name+",\n\nVerifica tu correo: "+link+"\n\nEl enlace vence en 24 horas.");}
    public void sendPasswordReset(String email,String name,String link){send(email,"Recupera tu contraseña","Hola "+name+",\n\nCrea una nueva contraseña: "+link+"\n\nEl enlace vence en 30 minutos.");}
    private void send(String to,String subject,String text){var message=new SimpleMailMessage();message.setFrom(from);message.setTo(to);message.setSubject(subject);message.setText(text);sender.send(message);}
}

