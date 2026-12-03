package app.gabiporelnorte.gabiporelnorte.business.shared.mail;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Service
public class MailService {

    private final JavaMailSender sender;

    @Value("${app.mail.from}")
    private String from;

    public void enviar(String to, String asunto, String texto, String replyTo) {
        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setFrom(from);
        mail.setTo(to);
        mail.setSubject(asunto);
        mail.setText(texto);
        if (replyTo != null) {
            mail.setReplyTo(replyTo);
        }
        sender.send(mail);
    }
}
