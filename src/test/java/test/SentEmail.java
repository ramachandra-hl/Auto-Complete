package test;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;

import java.io.File;
import java.util.List;

import static utility.EmailUtilities.*;

public class SentEmail extends TestConfig {
    private static final Logger logger = LoggerFactory.getLogger(SentEmail.class);
     String subject = System.getProperty("subject");
    @Test
    public void sendEmailWithAttachedFiles(){
        logger.info("Starting email sending test...");

        List<String> toEmails = List.of(System.getProperty("toEmails").split(","));
        List<String> ccEmails = List.of(System.getProperty("ccEmails").split(","));

        List<File> attachments = listFilesInFolder(String.valueOf(getLatestFolder("environmentalFiles")));
        String msgBody = "Hi Team, please find the attached files, kindly validate and share the reports.";

        sendEmailWithAttachments(toEmails, ccEmails, subject, msgBody, attachments);
    }
}
