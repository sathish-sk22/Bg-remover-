package com.example.Bgremover.Service;

import org.springframework.web.multipart.MultipartFile;

public interface RemoveBgservice {

    byte[] removeBackground(MultipartFile file);
}
