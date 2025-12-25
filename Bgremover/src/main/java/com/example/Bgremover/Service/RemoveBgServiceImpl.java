package com.example.Bgremover.Service;

import com.example.Bgremover.client.Clipdrop;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
@Service
@RequiredArgsConstructor
public class RemoveBgServiceImpl implements RemoveBgservice{

    @Value("${clipdrop.api}")
    private String apiKey;

    private final Clipdrop clipdrop;
    @Override
    public byte[] removeBackground(MultipartFile file) {
       return clipdrop.removeBackground(file,apiKey);
    }
}
