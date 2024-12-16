package utility;

import org.apache.commons.mail.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.*;

/**
 * Utility class for sending emails using Gmail's SMTP server.
 * Supports sending basic emails, emails with single or multiple attachments,
 * and utility methods to work with files in a directory.
 */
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

    /**
     * Sends a basic email to a recipient with a subject and message body.
     *
     * @param recipient The email address of the recipient.
     * @param subject The subject of the email.
     * @param messageBody The body content of the email.
     * @throws EmailException If an error occurs while sending the email.
     */
    public static void sendEmail(String recipient, String subject, String messageBody) throws EmailException {
        try {
            logger.info("Preparing to send email to {}", recipient);

            // Create a simple email object
            Email email = new SimpleEmail();
            email.setHostName("smtp.gmail.com");
            email.setSmtpPort(465);
            email.setAuthenticator(new DefaultAuthenticator(prop.getProperty("gmail"), prop.getProperty("gmail.app.password")));
            email.setSSLOnConnect(true);
            email.setFrom(prop.getProperty("gmail"));
            email.setSubject(subject);
            email.setMsg(messageBody);
            email.addTo(recipient);

            // Send the email
            logger.info("Sending email...");
            email.send();
            logger.info("Email sent successfully to {}", recipient);
        } catch (EmailException e) {
            logger.error("Error sending email to {}: {}", recipient, e.getMessage());
            throw e;
        }
    }

    /**
     * Sends an email with a single attachment.
     *
     * @param toEmail The recipient's email address.
     * @param subject The subject of the email.
     * @param messageBody The body content of the email.
     * @param attachmentPath The file to be attached to the email.
     */
    public static void sendEmailWithAttachment(String toEmail, String subject, String messageBody, File attachmentPath) {
        try {
            logger.info("Preparing to send email with attachment to {}", toEmail);

            // Create an email attachment object
            EmailAttachment attachment = new EmailAttachment();
            attachment.setPath(attachmentPath.getAbsolutePath());
            attachment.setDisposition(EmailAttachment.ATTACHMENT);
            attachment.setDescription("File attachment");
            attachment.setName(attachmentPath.getName());

            // Create a multi-part email object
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

            // Send the email
            logger.info("Sending email with attachment...");
            email.send();
            logger.info("Email sent successfully with attachment to {}", toEmail);
        } catch (EmailException e) {
            logger.error("Error sending email with attachment to {}: {}", toEmail, e.getMessage());
        }
    }

    /**
     * Sends an email with multiple attachments and multiple recipients (To and CC).
     *
     * @param toEmails A list of recipient email addresses (To).
     * @param ccEmails A list of email addresses to be added in CC.
     * @param subject The subject of the email.
     * @param messageBody The body content of the email.
     * @param attachments A list of files to be attached to the email.
     */
    public static void sendEmailWithAttachments(List<String> toEmails, List<String> ccEmails, String subject, String messageBody, List<File> attachments) {
        try {
            System.out.println(toEmails);
            System.out.println("cc : "+ ccEmails);
            logger.info("Preparing to send email with multiple attachments.");

            // Create a multi-part email object
            MultiPartEmail email = new MultiPartEmail();
            email.setHostName("smtp.gmail.com");
            email.setSmtpPort(465);
            email.setAuthentication(prop.getProperty("gmail"), prop.getProperty("gmail.app.password"));
            email.setSSLOnConnect(true);
            email.setFrom(prop.getProperty("gmail"));

            // Add multiple "To" recipients
            for (String toEmail : toEmails) {
                email.addTo(toEmail);
            }

            // Add multiple "CC" recipients
            for (String ccEmail : ccEmails) {
                email.addCc(ccEmail);
            }

            email.setSubject(subject);
            email.setMsg(messageBody);

            // Attach all files in the list
            for (File attachmentPath : attachments) {
                EmailAttachment attachment = new EmailAttachment();
                attachment.setPath(attachmentPath.getAbsolutePath());
                System.out.println("path : "+ attachmentPath.getAbsolutePath());
                attachment.setDisposition(EmailAttachment.ATTACHMENT);
                attachment.setDescription("File attachment");
                attachment.setName(attachmentPath.getName());
                email.attach(attachment);
            }

            // Send the email
            logger.info("Sending email with multiple attachments...");
            email.send();
            logger.info("Email sent successfully with multiple attachments!");
        } catch (EmailException e) {
            logger.error("Error sending email with multiple attachments: {}", e.getMessage());
        }
    }

    /**
     * Retrieves the latest file from a folder based on file extension and filename.
     *
     * @param folderPath The path to the folder where files are stored.
     * @param fileExtension The file extension (e.g., .txt, .jpg).
     * @param fileName A part of the filename to filter the files.
     * @return The latest file that matches the criteria, or null if no files found.
     */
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

    /**
     * Retrieves the latest folder from a directory based on the last modified timestamp.
     *
     * @param directoryPath The path to the directory where folders are stored.
     * @return The latest folder, or null if no folders are found.
     */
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

    /**
     * Lists all files in a specified folder.
     *
     * @param folderPath The path to the folder.
     * @return A list of files in the folder.
     */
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
}