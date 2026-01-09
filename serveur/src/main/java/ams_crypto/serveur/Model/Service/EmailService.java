package ams_crypto.serveur.Model.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {
    
    private final JavaMailSender mailSender;
    
    @Value("${app.frontend.url:#{'http://localhost:30080'}}")
    private String frontendUrl;
    
    @Value("${spring.mail.username:#{'noreply@cryptovault.com'}}")    
    private String fromEmail;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }
    
    /**
     * Envoie un email de réinitialisation de mot de passe
     */
    public void sendPasswordResetEmail(String toEmail, String token, String username) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        
        helper.setFrom(fromEmail);
        helper.setTo(toEmail);
        helper.setSubject("CryptoVault - Réinitialisation de votre mot de passe");
        
        String resetLink = frontendUrl + "/reset-password?token=" + token;
        
        String htmlContent = buildPasswordResetEmailHtml(username, resetLink);
        helper.setText(htmlContent, true);
        
        mailSender.send(message);
    }
    
    /**
     * Construit le contenu HTML de l'email
     */
    private String buildPasswordResetEmailHtml(String username, String resetLink) {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
            </head>
            <body style="margin: 0; padding: 0; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background-color: #0f172a;">
                <table role="presentation" style="width: 100%%; border-collapse: collapse;">
                    <tr>
                        <td align="center" style="padding: 40px 0;">
                            <table role="presentation" style="width: 600px; border-collapse: collapse; background-color: #1e293b; border-radius: 16px; overflow: hidden; box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.5);">
                                <!-- Header -->
                                <tr>
                                    <td style="padding: 40px 40px 30px; text-align: center; background: linear-gradient(135deg, #3b82f6, #8b5cf6);">
                                        <h1 style="margin: 0; color: white; font-size: 28px; font-weight: 700;">
                                            🔐 CryptoVault
                                        </h1>
                                        <p style="margin: 10px 0 0; color: rgba(255,255,255,0.9); font-size: 14px;">
                                            Votre plateforme de trading sécurisée
                                        </p>
                                    </td>
                                </tr>
                                
                                <!-- Content -->
                                <tr>
                                    <td style="padding: 40px;">
                                        <h2 style="margin: 0 0 20px; color: white; font-size: 22px; font-weight: 600;">
                                            Bonjour %s,
                                        </h2>
                                        <p style="margin: 0 0 20px; color: #94a3b8; font-size: 16px; line-height: 1.6;">
                                            Vous avez demandé la réinitialisation de votre mot de passe. Cliquez sur le bouton ci-dessous pour créer un nouveau mot de passe.
                                        </p>
                                        
                                        <!-- Button -->
                                        <table role="presentation" style="width: 100%%; border-collapse: collapse;">
                                            <tr>
                                                <td align="center" style="padding: 20px 0;">
                                                    <a href="%s" style="display: inline-block; padding: 16px 40px; background: linear-gradient(135deg, #3b82f6, #8b5cf6); color: white; text-decoration: none; font-size: 16px; font-weight: 600; border-radius: 12px; box-shadow: 0 4px 15px rgba(59, 130, 246, 0.4);">
                                                        Réinitialiser mon mot de passe
                                                    </a>
                                                </td>
                                            </tr>
                                        </table>
                                        
                                        <p style="margin: 20px 0; color: #64748b; font-size: 14px; line-height: 1.6;">
                                            Ce lien expirera dans <strong style="color: #fbbf24;">30 minutes</strong>.
                                        </p>
                                        
                                        <p style="margin: 20px 0 0; color: #64748b; font-size: 14px; line-height: 1.6;">
                                            Si vous n'avez pas demandé cette réinitialisation, ignorez simplement cet email. Votre mot de passe restera inchangé.
                                        </p>
                                        
                                        <!-- Alternative link -->
                                        <div style="margin-top: 30px; padding: 20px; background-color: #0f172a; border-radius: 8px;">
                                            <p style="margin: 0 0 10px; color: #64748b; font-size: 12px;">
                                                Si le bouton ne fonctionne pas, copiez ce lien dans votre navigateur :
                                            </p>
                                            <p style="margin: 0; color: #3b82f6; font-size: 12px; word-break: break-all;">
                                                %s
                                            </p>
                                        </div>
                                    </td>
                                </tr>
                                
                                <!-- Footer -->
                                <tr>
                                    <td style="padding: 30px 40px; background-color: #0f172a; text-align: center; border-top: 1px solid #334155;">
                                        <p style="margin: 0; color: #64748b; font-size: 12px;">
                                            © 2025 CryptoVault. Tous droits réservés.
                                        </p>
                                        <p style="margin: 10px 0 0; color: #475569; font-size: 11px;">
                                            Cet email a été envoyé automatiquement, merci de ne pas y répondre.
                                        </p>
                                    </td>
                                </tr>
                            </table>
                        </td>
                    </tr>
                </table>
            </body>
            </html>
            """.formatted(username, resetLink, resetLink);
    }
}