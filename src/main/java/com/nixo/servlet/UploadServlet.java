package com.nixo.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;


@MultipartConfig(
    fileSizeThreshold = 1024 * 10,
    maxFileSize = 10_485_760,      
    maxRequestSize = 20_971_520    
)
public class UploadServlet extends HttpServlet {

    private static final String UPLOAD_DIR = "D:/KP/Java/Nixo/uploads/";

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("application/json");

        try {

            Part file = req.getPart("file");

            if (file == null || file.getSize() == 0) {
                resp.getWriter().write("{\"error\":\"No file received\"}");
                return;
            }

            String originalName = file.getSubmittedFileName();
            String ext = "";

            int idx = originalName.lastIndexOf('.');
            if (idx != -1) {
                ext = originalName.substring(idx + 1).toLowerCase();
            }

            if (!ext.matches("jpg|jpeg|png|webp")) {
                resp.getWriter().write("{\"error\":\"Invalid file type\"}");
                return;
            }

            String newName = UUID.randomUUID().toString() + "." + ext;

            String uploadsPath = "D:/KP/Java/Nixo/uploads/";
            Path uploadDir = Path.of(uploadsPath);

            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            Path target = uploadDir.resolve(newName);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            String fileUrl = req.getContextPath() + "/uploads/" + newName;

            resp.getWriter().write("{\"url\":\"" + fileUrl + "\"}");

        } catch (Exception ex) {
            ex.printStackTrace();  // <<< PRINT REAL ERROR
            resp.getWriter().write("{\"error\":\"" + ex.getMessage() + "\"}");
        }
    }
}
