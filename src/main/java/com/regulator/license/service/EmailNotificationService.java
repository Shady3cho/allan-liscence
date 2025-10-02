package com.regulator.license.service;

import com.regulator.license.domain.License;
import com.regulator.license.repository.LicenseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailNotificationService {

    private final LicenseRepository licenseRepository;
    private final JavaMailSender mailSender;

    @Value("${app.email.from:noreply@regulator.com}")
    private String fromEmail;

    @Value("${app.email.enabled:false}")
    private boolean emailEnabled;

    @Scheduled(cron = "${app.email.schedule:0 0 9 * * *}") // Daily at 9 AM
    @Transactional(readOnly = true)
    public void sendExpiryNotifications() {
        if (!emailEnabled) {
            log.info("Email notifications are disabled");
            return;
        }

        LocalDate now = LocalDate.now();
        LocalDate sixMonthsFromNow = now.plusMonths(6);
        LocalDate threeMonthsFromNow = now.plusMonths(3);
        LocalDate oneMonthFromNow = now.plusMonths(1);

        // Find licenses expiring in 6, 3, or 1 month
        List<License> expiringSoon = licenseRepository.findAll().stream()
                .filter(license -> {
                    LocalDate expiryDate = license.getIssueDate().plusYears(license.getValidityPeriodYears());
                    return !expiryDate.isAfter(sixMonthsFromNow);
                })
                .collect(java.util.stream.Collectors.toList());

        for (License license : expiringSoon) {
            LocalDate expiryDate = license.getIssueDate().plusYears(license.getValidityPeriodYears());

            if (expiryDate.isEqual(sixMonthsFromNow) ||
                expiryDate.isEqual(threeMonthsFromNow) ||
                expiryDate.isEqual(oneMonthFromNow)) {

                sendExpiryEmail(license, expiryDate);
            }
        }
    }

    public void sendExpiryEmail(License license, LocalDate expiryDate) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(license.getEmail());
            message.setSubject("License Expiry Notification - " + license.getClass().getSimpleName());

            String body = String.format(
                """
                Dear %s,

                This is a notification that your %s license will expire on %s.

                License Details:
                - License ID: %d
                - Company: %s
                - Issue Date: %s
                - Expiry Date: %s
                - Years Before Expiry: %d

                Please ensure you renew your license before the expiry date to avoid any service interruptions.

                Best regards,
                Regulator Licensing Department
                """,
                license.getCompanyName(),
                license.getClass().getSimpleName(),
                expiryDate,
                license.getId(),
                license.getCompanyName(),
                license.getIssueDate(),
                expiryDate,
                license.yearsBeforeExpiry()
            );

            message.setText(body);
            mailSender.send(message);

            log.info("Expiry notification sent to {} for license {}", license.getEmail(), license.getId());
        } catch (Exception e) {
            log.error("Failed to send email to {} for license {}: {}",
                     license.getEmail(), license.getId(), e.getMessage());
        }
    }
}
