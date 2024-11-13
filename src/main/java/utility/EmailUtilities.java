package utility;

import org.apache.commons.mail.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.*;

public class EmailUtilities {

    private static final Logger logger = LoggerFactory.getLogger(EmailUtilities.class);
    private static final Properties prop = new Properties();

    static {
        try {
            FileInputStream files = new FileInputStream("configurations/CommonConfig.properties");
            prop.load(files);
            logger.info("Loaded Gmail configuration: {}", prop.getProperty("gmail"));
        } catch (IOException e) {
            logger.error("Failed to load configuration file: {}", e.getMessage());
        }
    }

    // Method to send a basic email
    public static void sendEmail(String recipient, String subject, String messageBody) throws EmailException {
        try {
            logger.info("Preparing to send email to {}", recipient);

            Email email = new SimpleEmail();
            email.setHostName("smtp.gmail.com");
            email.setSmtpPort(465);
            email.setAuthenticator(new DefaultAuthenticator(prop.getProperty("gmail"), prop.getProperty("gmail.app.password")));
            email.setSSLOnConnect(true);
            email.setFrom(prop.getProperty("gmail"));
            email.setSubject(subject);
            email.setMsg(messageBody);
            email.addTo(recipient);

            logger.info("Sending email...");
            email.send();
            logger.info("Email sent successfully to {}", recipient);
        } catch (EmailException e) {
            logger.error("Error sending email to {}: {}", recipient, e.getMessage());
            throw e;  // Re-throw the exception after logging
        }
    }

    // Method to send an email with a single attachment
    public static void sendEmailWithAttachment(String toEmail, String subject, String messageBody, File attachmentPath) {
        try {
            logger.info("Preparing to send email with attachment to {}", toEmail);

            EmailAttachment attachment = new EmailAttachment();
            attachment.setPath(attachmentPath.getAbsolutePath());
            attachment.setDisposition(EmailAttachment.ATTACHMENT);
            attachment.setDescription("File attachment");
            attachment.setName(attachmentPath.getName());

            MultiPartEmail email = new MultiPartEmail();
            email.setHostName("smtp.gmail.com");
            email.setSmtpPort(465);
            email.setAuthentication(prop.getProperty("gmail"), prop.getProperty("gmail.app.password"));
            email.setSSLOnConnect(true);
            email.setFrom(prop.getProperty("gmail"));
            email.addTo(toEmail);
            email.setSubject(subject);
            email.setMsg(messageBody);
            email.attach(attachment);

            logger.info("Sending email with attachment...");
            email.send();
            logger.info("Email sent successfully with attachment to {}", toEmail);
        } catch (EmailException e) {
            logger.error("Error sending email with attachment to {}: {}", toEmail, e.getMessage());
        }
    }

    // Method to send an email with multiple attachments
    public static void sendEmailWithAttachments(List<String> toEmails, List<String> ccEmails, String subject, String messageBody, List<File> attachments) {
        try {
            logger.info("Preparing to send email with multiple attachments.");

            MultiPartEmail email = new MultiPartEmail();
            email.setHostName("smtp.gmail.com");
            email.setSmtpPort(465);
            email.setAuthentication(prop.getProperty("gmail"), prop.getProperty("gmail.app.password"));
            email.setSSLOnConnect(true);
            email.setFrom(prop.getProperty("gmail"));

            // Add multiple "To" addresses
            for (String toEmail : toEmails) {
                email.addTo(toEmail);
            }

            // Add multiple "CC" addresses
            for (String ccEmail : ccEmails) {
                email.addCc(ccEmail);
            }

            email.setSubject(subject);
            email.setMsg(messageBody);

            // Attach multiple files
            for (File attachmentPath : attachments) {
                EmailAttachment attachment = new EmailAttachment();
                attachment.setPath(attachmentPath.getAbsolutePath());
                attachment.setDisposition(EmailAttachment.ATTACHMENT);
                attachment.setDescription("File attachment");
                attachment.setName(attachmentPath.getName());
                email.attach(attachment);
            }

            logger.info("Sending email with multiple attachments...");
            email.send();
            logger.info("Email sent successfully with multiple attachments!");
        } catch (EmailException e) {
            logger.error("Error sending email with multiple attachments: {}", e.getMessage());
        }
    }

    // Get the latest file from a folder based on extension and filename
    public static File getLatestFile(String folderPath, String fileExtension, String fileName) {
        File folder = new File(folderPath);
        File[] files = folder.listFiles((dir, name) -> name.endsWith(fileExtension));

        if (files == null || files.length == 0) {
            logger.warn("No files found in folder: {}", folderPath);
            return null;
        }

        File latestFile = files[0];
        for (File file : files) {
            if (file.lastModified() > latestFile.lastModified() && file.getName().contains(fileName)) {
                latestFile = file;
            }
        }

        logger.info("Latest file found: {}", latestFile.getName());
        return latestFile;
    }

    // Get the latest folder in a directory
    public static File getLatestFolder(String directoryPath) {
        File[] folders = new File(directoryPath).listFiles(File::isDirectory);
        if (folders == null || folders.length == 0) {
            logger.warn("No folders found in directory: {}", directoryPath);
            return null;
        }

        File latestFolder = folders[0];
        for (File folder : folders) {
            if (folder.lastModified() > latestFolder.lastModified()) {
                latestFolder = folder;
            }
        }

        logger.info("Latest folder found: {}", latestFolder.getName());
        return latestFolder;
    }

    // List all files in a folder
    public static List<File> listFilesInFolder(String folderPath) {
        File folder = new File(folderPath);
        File[] listOfFiles = folder.listFiles();
        List<File> fileList = new ArrayList<>();

        if (listOfFiles != null) {
            for (File file : listOfFiles) {
                if (file.isFile()) {
                    fileList.add(file);
                }
            }
        } else {
            logger.warn("The folder is empty or does not exist: {}", folderPath);
        }
        return fileList;
    }

    // Test the email sending functionality
//    public static void main(String[] args) {
//        logger.info("Starting email sending test...");
//
//        List<String> toEmails = List.of("nitishk.hlc@homelane.com");
//        List<String> ccEmails = List.of("ramachanndra2001@gmail.com");
//        List<File> attachments = listFilesInFolder(String.valueOf(getLatestFolder("environmentalFiles")));
//        String msgBody = "Hi Team, please find the attached files, kindly validate and share the reports.";
//
//        sendEmailWithAttachments(toEmails, ccEmails, "Test Subject", msgBody, attachments);
//    }
}
