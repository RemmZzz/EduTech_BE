package com.edutech.email;

import com.sendgrid.Method;
import com.sendgrid.Request;
import com.sendgrid.SendGrid;
import com.sendgrid.helpers.mail.Mail;
import com.sendgrid.helpers.mail.objects.Content;
import com.sendgrid.helpers.mail.objects.Email;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class SendGridEmailService implements EmailService {

    @Value("${sendgrid.api-key:}")
    private String apiKey;

    @Value("${sendgrid.from-email:no-reply@edutech.local}")
    private String fromEmail;

    @Value("${sendgrid.from-name:EduTech}")
    private String fromName;

    @Override
    public void send(String toEmail, String subject, String content) {
        // Local dev: nếu chưa set API key thì chỉ log
        if (apiKey == null || apiKey.isBlank()) {
            System.out.printf("[EmailStub] To=%s | Subject=%s | Body=%s%n", toEmail, subject, content);
            return;
        }
        try {
            Email from = new Email(fromEmail, fromName);
            Email to = new Email(toEmail);
            Content body = new Content("text/plain", content);
            Mail mail = new Mail(from, subject, to, body);

            SendGrid sg = new SendGrid(apiKey);
            Request req = new Request();
            req.setMethod(Method.POST);
            req.setEndpoint("mail/send");
            req.setBody(mail.build());
            sg.api(req);
        } catch (Exception e) {
            throw new RuntimeException("Failed to send email: " + e.getMessage(), e);
        }
    }
}
