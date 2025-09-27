package com.example.appointmentscheduler.service;

import java.time.LocalDate;
import java.time.ZoneId;

import org.springframework.stereotype.Service;

import com.example.appointmentscheduler.config.AppProperties;
import com.example.appointmentscheduler.dto.EntitiesResponse;
import com.example.appointmentscheduler.dto.FinalAppointmentResponse;
import com.example.appointmentscheduler.dto.GuardrailResponse;
import com.example.appointmentscheduler.dto.NormalizationResponse;
import com.example.appointmentscheduler.dto.OcrResponse;
import com.example.appointmentscheduler.dto.ParseAllResponse;
import com.example.appointmentscheduler.util.DepartmentMapper;

@Service
public class PipelineService {

    private final OcrService ocrService;
    private final EntityExtractionService entityService;
    private final NormalizationService normalizationService;
    private final AppProperties props;

    public PipelineService(OcrService ocrService, EntityExtractionService entityService, NormalizationService normalizationService, AppProperties props) {
        this.ocrService = ocrService;
        this.entityService = entityService;
        this.normalizationService = normalizationService;
        this.props = props;
    }

    public ParseAllResponse parseFromText(String text, LocalDate baseDate, ZoneId zone) {
        OcrResponse ocr = ocrService.fromText(text);
        return runPipeline(ocr, baseDate, zone);
    }

    public ParseAllResponse parseFromImage(org.springframework.web.multipart.MultipartFile image, String overrideText, LocalDate baseDate, ZoneId zone) {
        OcrResponse ocr = (overrideText != null && !overrideText.isBlank()) ? ocrService.fromText(overrideText) : ocrService.fromImage(image);
        return runPipeline(ocr, baseDate, zone);
    }

    private ParseAllResponse runPipeline(OcrResponse ocr, LocalDate baseDate, ZoneId zone) {
        EntitiesResponse ents = entityService.extract(ocr.raw_text());
        String deptKey = ents.entities().get("department");
        String departmentCanonical = DepartmentMapper.map(deptKey);
        NormalizationResponse norm = normalizationService.normalize(
                ents.entities().get("date_phrase"),
                ents.entities().get("time_phrase"),
                zone == null ? ZoneId.of(props.getTimezone()) : zone,
                baseDate
        );

        Object finalResult;
        if (departmentCanonical == null) {
            finalResult = GuardrailResponse.needsClarification("Ambiguous or missing department");
        } else if (norm.normalized().date() == null) {
            finalResult = GuardrailResponse.needsClarification("Ambiguous or missing date");
        } else if (norm.normalized().time() == null) {
            finalResult = GuardrailResponse.needsClarification("Ambiguous or missing time");
        } else {
            FinalAppointmentResponse.Appointment appt = new FinalAppointmentResponse.Appointment(
                    departmentCanonical,
                    norm.normalized().date(),
                    norm.normalized().time(),
                    norm.normalized().tz()
            );
            finalResult = new FinalAppointmentResponse(appt, "ok");
        }
        return new ParseAllResponse(ocr, ents, norm, finalResult);
    }
}
