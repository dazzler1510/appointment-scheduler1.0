package com.example.appointmentscheduler.service;

import com.example.appointmentscheduler.config.AppProperties;
import com.example.appointmentscheduler.dto.OcrResponse;
import com.example.appointmentscheduler.exception.BadRequestException;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

@Service
public class OcrService {

    private final AppProperties props;
    public OcrService(AppProperties props) { this.props = props; }

    public OcrResponse fromText(String text) {
        if (text == null || text.isBlank()) throw new BadRequestException("text cannot be empty");
        return new OcrResponse(text, 0.90);
    }

    public OcrResponse fromImage(MultipartFile image) {
        if (image == null || image.isEmpty()) throw new BadRequestException("image is required");
        try {
            File tmp = File.createTempFile("ocr_", "_" + image.getOriginalFilename());
            image.transferTo(tmp);
            try {
                Tesseract t = new Tesseract();
                if (props.getTesseract().getDatapath() != null && !props.getTesseract().getDatapath().isBlank()) {
                    t.setDatapath(props.getTesseract().getDatapath());
                }
                t.setLanguage("eng");
                String text = t.doOCR(tmp);
                text = text == null ? "" : text.trim();
                double conf = text.isEmpty() ? 0.3 : 0.85;
                return new OcrResponse(text, conf);
            } catch (TesseractException e) {
                throw new RuntimeException("OCR failed: " + e.getMessage(), e);
            } finally {
                tmp.delete();
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to process image: " + e.getMessage(), e);
        }
    }
}
