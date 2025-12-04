package com.gaston.httpserver.http.core.io;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URLConnection;

public class WebRootHandler {

    private final File webRoot;

    public WebRootHandler(String webRootPath) throws WebRootNotFoundException {
        webRoot = new File(webRootPath);
        if (!webRoot.exists() || !webRoot.isDirectory()) {
            throw new WebRootNotFoundException("Webroot provided does not exist or is not a folder");
        }
    }

    private boolean isPathValid(String relativePath) {
        File file = new File(webRoot, relativePath);

        if (!file.exists() || file.isDirectory()) {
            return false;
        }

        try {
            if (file.getCanonicalPath().startsWith(webRoot.getCanonicalPath())) {
                return true;
            }
        } catch (IOException e) {

            return false;
        }
        return false;
    }

    private String getSanitizedPath(String relativePath) {
        if (relativePath.equals("/") || relativePath.isEmpty()) {
            return "index.html";
        }

        if (relativePath.startsWith("/")) {
            return relativePath.substring(1);
        }

        return relativePath;
    }


    public String getFileMimeType(String relativePath) throws FileNotFoundException {
        String sanitizedPath = getSanitizedPath(relativePath);

        if (!isPathValid(sanitizedPath)) {
            throw new FileNotFoundException("File not found: " + relativePath);
        }

        File file = new File(webRoot, sanitizedPath);

        String mimeType = URLConnection.getFileNameMap().getContentTypeFor(file.getName());

        if (mimeType == null) {
            return "application/octet-stream";
        }

        return mimeType;
    }


    public byte[] getFileByteArrayData(String relativePath) throws FileNotFoundException, ReadFileException {
        String sanitizedPath = getSanitizedPath(relativePath);

        if (!isPathValid(sanitizedPath)) {
            throw new FileNotFoundException("File not found: " + relativePath);
        }

        File file = new File(webRoot, sanitizedPath);
        try (FileInputStream fileInputStream = new FileInputStream(file)) {
            byte[] fileBytes = new byte[(int) file.length()];
            fileInputStream.read(fileBytes);
            return fileBytes;
        } catch (IOException e) {
            throw new ReadFileException(e);
        }
    }
}