package com.camera.manage;

import jakarta.el.MethodNotFoundException;
import jdk.jshell.spi.ExecutionControl;
import org.springframework.web.multipart.MultipartFile;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

public class WebImage implements MultipartFile {


    private String imageType;
    private byte[] img;


    WebImage(String type, byte[] data)
    {
        imageType = type;
        img = data;
    }

    @Override
    public String getName() {
        return "image";
    }

    @Override
    public String getOriginalFilename() {
        return "img";
    }

    @Override
    public String getContentType() {
        return imageType;
    }

    @Override
    public boolean isEmpty() {
        return img == null;
    }

    @Override
    public long getSize() {
        return img.length;
    }

    @Override
    public byte[] getBytes() throws IOException {
        return img.clone();
    }

    @Override
    public InputStream getInputStream() throws IOException {
        throw new MethodNotFoundException();
    }

    @Override
    public void transferTo(File dest) throws IOException, IllegalStateException {

    }
}
