package test;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static utility.EmailUtilities.*;
import static utility.PropertiesReader.TwoddRequired;
import static utility.PropertiesReader.emailSubject;

public class SentEmail extends TestConfig {
    private static final Logger logger = LoggerFactory.getLogger(SentEmail.class);

    @Test
    public void sendEmailWithAttachedFiles() {
        logger.info("Starting email sending test...");

        // Get email lists with defaults, exclusions, and additions
        List<String> toEmails = getEmails(
                "toEmails",
                List.of( ""),
                getEmailsFromProperty("toExcludedEmails"),
                getEmailsFromProperty("toAdditionEmails")
        );

        List<String> ccEmails = getEmails(
                "ccEmails",
                List.of(""),
                getEmailsFromProperty("ccExcludedEmails"),
                getEmailsFromProperty("ccAdditionEmails")
        );

        // Get subject
        String subject = getSubject();

        // Get attachments
        List<File> attachments = listFilesInFolder(String.valueOf(getLatestFolder("environmentalFiles")));
      if (TwoddRequired.equals("true")) {
          attachments.add(new File("2DImageLinks.txt"));
      }
        String msgBody = emailSubject;

        // Send email
        sendEmailWithAttachments(toEmails, ccEmails, subject, msgBody, attachments);
        logger.info("Email sent successfully.");
    }

    private List<String> getEmails(String propertyName, List<String> defaultEmails, List<String> excludedEmails, List<String> additionalEmails) {
        String propertyValue = System.getProperty(propertyName);
        List<String> emails;

        // Use property value if provided, otherwise default emails
        if (propertyValue != null && !propertyValue.isEmpty()) {
            emails = new ArrayList<>(List.of(propertyValue.split(",")));
        } else {
            emails = new ArrayList<>(defaultEmails);
        }

        // Remove excluded emails using a for loop
        List<String> filteredEmails = new ArrayList<>();
        for (String email : emails) {
            if (!excludedEmails.contains(email)) {
                filteredEmails.add(email);
            }
        }

        // Add additional emails, avoiding duplicates
        for (String email : additionalEmails) {
            if (!filteredEmails.contains(email)) {
                filteredEmails.add(email);
            }
        }

        return filteredEmails;
    }

    private List<String> getEmailsFromProperty(String propertyName) {
        String propertyValue = System.getProperty(propertyName);
        if (propertyValue != null && !propertyValue.isEmpty()) {
            return List.of(propertyValue.split(","));
        }
        return List.of(); // Return empty list if no property provided
    }

    private String getSubject() {
        String subjectProperty = System.getProperty("subject");
        if (subjectProperty != null && !subjectProperty.isEmpty()) {
            return subjectProperty;
        }
        return "Default Subject";
    }
}
