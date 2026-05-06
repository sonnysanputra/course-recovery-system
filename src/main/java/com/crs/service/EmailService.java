package com.crs.service;

import com.crs.config.AppConfig;
import com.crs.exception.CrsException;
import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.Properties;

/**
 * Email notifications via Jakarta Mail (SMTP).
 *
 * <p><b>Dry-run mode.</b> When {@code mail.dry-run=true} in app.properties, no
 * real emails are sent — instead each message is appended to
 * {@code data/email_outbox.log} so you can inspect what would have been sent.
 * This is the default for local development and the test suite.
 *
 * <p><b>Credentials.</b> Read from {@link AppConfig}, which reads from
 * {@code app.properties} (gitignored). Never bake credentials into source.
 */
public class EmailService {

    private final AppConfig config;
    private final Path outboxLog;

    public EmailService(AppConfig config, Path dataDirectory) {
        this.config = config;
        this.outboxLog = dataDirectory.resolve("email_outbox.log");
    }

    public boolean send(String to, String subject, String body) {
        return send(to, subject, body, null);
    }

    /** @param attachment optional file path to attach; null for none. */
    public boolean send(String to, String subject, String body, Path attachment) {
        if (config.mailDryRun()) {
            return logDryRun(to, subject, body, attachment);
        }
        try {
            Properties props = new Properties();
            props.put("mail.smtp.host", config.mailHost());
            props.put("mail.smtp.port", config.mailPort());
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");

            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(config.mailUsername(), config.mailPassword());
                }
            });

            Message msg = new MimeMessage(session);
            msg.setFrom(new InternetAddress(config.mailUsername()));
            msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            msg.setSubject(subject);

            MimeMultipart multipart = new MimeMultipart();
            MimeBodyPart text = new MimeBodyPart();
            text.setText(body);
            multipart.addBodyPart(text);

            if (attachment != null && Files.exists(attachment)) {
                MimeBodyPart attach = new MimeBodyPart();
                attach.attachFile(attachment.toFile());
                multipart.addBodyPart(attach);
            }

            msg.setContent(multipart);
            Transport.send(msg);
            return true;
        } catch (MessagingException | IOException e) {
            throw new CrsException("Failed to send email to " + to, e);
        }
    }

    /** Friendly named senders used by other services. */
    public boolean sendAccountConfirmation(String to, String displayName) {
        return send(to, "Account Created — Course Recovery System",
                "Hi " + displayName + ",\n\n"
                        + "Your CRS account has been created. Please contact an administrator "
                        + "to receive your initial password.\n\n"
                        + "— Course Recovery System");
    }

    public boolean sendPasswordResetToken(String to, String token) {
        return send(to, "Password Reset Token — CRS",
                "A password reset was requested for your account.\n\n"
                        + "Reset code: " + token + "\n\n"
                        + "If you did not request this, you can safely ignore this email.");
    }

    public boolean sendReportEmail(String to, String studentName, Path pdfPath) {
        return send(to,
                "Academic Performance Report — " + studentName,
                "Hi " + studentName + ",\n\nPlease find your academic report attached.\n\n— CRS",
                pdfPath);
    }

    private boolean logDryRun(String to, String subject, String body, Path attachment) {
        String entry = """
                ── EMAIL (DRY RUN) ─────────────────────────────────────
                At:         %s
                To:         %s
                Subject:    %s
                Attachment: %s
                Body:
                %s
                ─────────────────────────────────────────────────────────
                """.formatted(Instant.now(), to, subject,
                attachment == null ? "(none)" : attachment.getFileName(),
                body);
        try {
            Files.createDirectories(outboxLog.getParent());
            Files.writeString(outboxLog, entry,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            return true;
        } catch (IOException e) {
            throw new CrsException("Failed to write dry-run email log", e);
        }
    }
}
