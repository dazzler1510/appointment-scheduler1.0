package com.example.appointmentscheduler.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "app")
public class AppProperties {
    private String timezone = "Asia/Kolkata";
    private TesseractProps tesseract = new TesseractProps();

    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }

    public TesseractProps getTesseract() { return tesseract; }
    public void setTesseract(TesseractProps tesseract) { this.tesseract = tesseract; }

    public static class TesseractProps {
        private String datapath = "";
        public String getDatapath() { return datapath; }
        public void setDatapath(String datapath) { this.datapath = datapath; }
    }
}
