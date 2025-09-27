package com.example.appointmentscheduler.controller;

import com.example.appointmentscheduler.config.AppProperties;
import com.example.appointmentscheduler.dto.ParseAllResponse;
import com.example.appointmentscheduler.dto.TextInputRequest;
import com.example.appointmentscheduler.service.PipelineService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.ZoneId;

@RestController
@RequestMapping("/api/v1/appointments")
public class ParserController {

    private final PipelineService pipeline;
    private final AppProperties props;

    public ParserController(PipelineService pipeline, AppProperties props) {
        this.pipeline = pipeline;
        this.props = props;
    }

    @PostMapping(value = "/parse/text", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ParseAllResponse parseText(
            @RequestHeader(name = "X-Ref-Date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate refDate,
            @RequestHeader(name = "X-TZ", required = false) String tz,
            @RequestBody @Valid TextInputRequest req
    ) {
        ZoneId zone = tz != null ? ZoneId.of(tz) : ZoneId.of(props.getTimezone());
        return pipeline.parseFromText(req.text(), refDate, zone);
    }

    @PostMapping(value = "/parse/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ParseAllResponse parseImage(
            @RequestHeader(name = "X-Ref-Date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate refDate,
            @RequestHeader(name = "X-TZ", required = false) String tz,
            @RequestPart("image") MultipartFile image,
            @RequestPart(name = "overrideText", required = false) String overrideText
    ) {
        ZoneId zone = tz != null ? ZoneId.of(tz) : ZoneId.of(props.getTimezone());
        return pipeline.parseFromImage(image, overrideText, refDate, zone);
    }

    @GetMapping("/health")
    public String health() {
        return "ok";
    }
}
