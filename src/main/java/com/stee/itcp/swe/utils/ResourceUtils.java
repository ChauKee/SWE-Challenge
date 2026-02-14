package com.stee.itcp.swe.utils;

import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;

public final class ResourceUtils {

    public static InputStream loadFile(String filePath) {
        try {
            return Files.newInputStream(Paths.get(filePath));
        } catch (IOException ioe) {

        }
        try {
            return new ClassPathResource(filePath).getInputStream();
        } catch (IOException ioe) {
            throw new RuntimeException(ioe);
        }
    }

}
