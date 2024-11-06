package utility;

import java.io.File;
import org.apache.commons.mail.*;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

public class SendEmail {
    public static void sendEmail(String recipient, String subject, String messageBody) throws EmailException, IOException {
        Properties prop = new Properties();

        FileInputStream files = null;
        try {
            files = new FileInputStream("configurations/config.properties");
        } catch (Exception e) {
            System.out.println(e);
        }
        prop.load(files);
        Email email = new SimpleEmail();
        email.setHostName("smtp.gmail.com");
        email.setSmtpPort(465);
        email.setAuthenticator(new DefaultAuthenticator(prop.getProperty("gmail"), prop.getProperty("gmail.app.password")));
        email.setSSLOnConnect(true);
        email.setFrom(prop.getProperty("gmail"));
        email.setSubject(subject);
        email.setMsg(messageBody);
        email.addTo(recipient);
        email.send();

    }

    public static void sendEmailWithAttachment(String toEmail, String subject, String messageBody, File attachmentPath) {
        try {
            // Create the attachment
            EmailAttachment attachment = new EmailAttachment();
            System.out.println(String.valueOf(attachmentPath));
            attachment.setPath(String.valueOf(attachmentPath));
            attachment.setDisposition(EmailAttachment.ATTACHMENT);
            attachment.setDescription("File attachment");
            attachment.setName("Attachment");
            MultiPartEmail email = new MultiPartEmail();
            email.setHostName("smtp.gmail.com");
            email.setSmtpPort(465);
            email.setAuthentication("ramachanndra2001@gmail.com", "dbcwgvisvdcuefvu");
            email.setSSLOnConnect(true);

            email.setFrom("ramachanndra2001@gmail.com");
            email.addTo(toEmail);
            email.setSubject(subject);
            email.setMsg(messageBody);
            email.attach(attachment);
            email.send();

            System.out.println("Email sent successfully with attachment!");

        } catch (EmailException e) {
            e.printStackTrace();
        }
    }

    public static void sendEmailWithAttachments(String toEmail, String subject, String messageBody, List<File> attachments) {
        try {
            MultiPartEmail email = new MultiPartEmail();
            email.setHostName("smtp.gmail.com");
            email.setSmtpPort(465);
            email.setAuthentication("ramachanndra2001@gmail.com", "dbcwgvisvdcuefvu");
            email.setSSLOnConnect(true);

            email.setFrom("ramachanndra2001@gmail.com");
            email.addTo(toEmail);
            email.setSubject(subject);
            email.setMsg(messageBody);

            // Attach multiple files
            for (File attachmentPath : attachments) {
                EmailAttachment attachment = new EmailAttachment();
                System.out.println(String.valueOf(attachmentPath));
                attachment.setPath(String.valueOf(attachmentPath));
                attachment.setDisposition(EmailAttachment.ATTACHMENT);
                attachment.setDescription("File attachment");
                attachment.setName(attachmentPath.getName());
                email.attach(attachment);
            }

            email.send();
            System.out.println("Email sent successfully with attachments!");

        } catch (EmailException e) {
            e.printStackTrace();
        }
    }

    public static File getLatestFile(String folderPath, String fileExtension, String fileName) {
        File folder = new File(folderPath);
        File[] files = folder.listFiles((dir, name) -> name.endsWith(fileExtension));

        if (files == null || files.length == 0) {
            return null;
        }
        File latestFile = files[0];
        for (File file : files) {
            if (file.lastModified() > latestFile.lastModified() && file.getName().contains(fileName)) {
                latestFile = file;
            }
        }

        return latestFile; // Return the latest file
    }

    public static File getLatestFolder(String directoryPath) {
        File[] folders = new File(directoryPath).listFiles(File::isDirectory);
        if (folders == null || folders.length == 0) return null;

        File latestFolder = folders[0];
        for (File folder : folders) {
            if (folder.lastModified() > latestFolder.lastModified()) {
                latestFolder = folder;
            }
        }

        return latestFolder;
    }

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
            System.out.println("The folder is empty or does not exist.");
        }

        return fileList;
    }

    public static void main(String[] args) {
        System.out.println(listFilesInFolder("download"));
        sendEmailWithAttachments("civilramachandra2001@gmail.com", "send", "me", listFilesInFolder("download")  );
    }
}
