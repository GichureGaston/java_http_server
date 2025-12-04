package com.gaston.httpserver.core.io;

import com.gaston.httpserver.http.core.io.WebRootHandler;
import com.gaston.httpserver.http.core.io.WebRootNotFoundException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class WebRootHandlerTest {

    private WebRootHandler webRootHandler;
    private String webRootPath;

    @BeforeAll
    public void beforeClass() throws IOException, WebRootNotFoundException {
        // Create a temporary webroot for testing
        File tempDir = new File("target/test-webroot");
        if (!tempDir.exists()) {
            tempDir.mkdirs();
        }
        webRootPath = tempDir.getAbsolutePath();

        // Create dummy files for testing
        new File(webRootPath, "index.html").createNewFile();
        new File(webRootPath, "logo.png").createNewFile();
        new File(webRootPath, "favicon.ico").createNewFile();

        webRootHandler = new WebRootHandler(webRootPath);
    }

    @Test
    void constructorGoodPath() {
        assertDoesNotThrow(() -> new WebRootHandler(webRootPath));
    }

    @Test
    void constructorBadPath() {
        assertThrows(WebRootNotFoundException.class, () -> new WebRootHandler("non-existent-directory-12345"));
    }

    @Test
    void getFileMimeType_RootPath_ReturnsHtml() throws FileNotFoundException {
        String mimeType = webRootHandler.getFileMimeType("/");
        assertEquals("text/html", mimeType);
    }

    @Test
    void getFileMimeType_EmptyPath_ReturnsHtml() throws FileNotFoundException {
        String mimeType = webRootHandler.getFileMimeType("");
        assertEquals("text/html", mimeType);
    }

    @Test
    void getFileMimeType_PngFile_ReturnsPng() throws FileNotFoundException {
        String mimeType = webRootHandler.getFileMimeType("/logo.png");
        assertEquals("image/png", mimeType);
    }

    @Test
    void getFileMimeType_UnknownExtension_ReturnsDefault() throws FileNotFoundException {
        String mimeType = webRootHandler.getFileMimeType("/favicon.ico");
        assertEquals("application/octet-stream", mimeType);
    }

    @Test
    void getFileMimeType_FileNotFound() {
        assertThrows(FileNotFoundException.class, () -> webRootHandler.getFileMimeType("/non-existent-file.html"));
    }

    @Test
    void getFileByteArrayData_RootPath_ReturnsData() {
        assertDoesNotThrow(() -> {
            byte[] data = webRootHandler.getFileByteArrayData("/");
            assertNotNull(data);
        });
    }

    @Test
    void getFileByteArrayData_SpecificFile_ReturnsData() {
        assertDoesNotThrow(() -> {
            byte[] data = webRootHandler.getFileByteArrayData("/index.html");
            assertNotNull(data);
        });
    }

    @Test
    void getFileByteArrayData_FileNotFound() {
        assertThrows(FileNotFoundException.class, () -> webRootHandler.getFileByteArrayData("/non-existent-file.html"));
    }

    @Test
    void getFileByteArrayData_PathTraversal_ThrowsFileNotFound() {
        // Attempt to access a file outside the webroot
        assertThrows(FileNotFoundException.class, () -> webRootHandler.getFileByteArrayData("../pom.xml"));
    }
}