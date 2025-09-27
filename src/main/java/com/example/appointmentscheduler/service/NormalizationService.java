package com.example.appointmentscheduler.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.appointmentscheduler.config.AppProperties;
import com.example.appointmentscheduler.dto.NormalizationResponse;
import com.example.appointmentscheduler.util.DateTimeParserUtil;

@Service
public class NormalizationService {

    private final AppProperties props;
    public NormalizationService(AppProperties props) { this.props = props; }

    public NormalizationResponse normalize(String datePhrase, String timePhrase, ZoneId zone, LocalDate baseDate) {
        if (zone == null) zone = ZoneId.of(props.getTimezone());
        if (baseDate == null) baseDate = LocalDate.now(zone);

        Optional<DateTimeParserUtil.ParsedDate> date = datePhrase == null ? Optional.empty()
                : DateTimeParserUtil.parseDate(datePhrase, baseDate);
        Optional<DateTimeParserUtil.ParsedTime> time = timePhrase == null ? Optional.empty()
                : DateTimeParserUtil.parseTime(timePhrase);

        double conf = 0.5;
        String dateStr = null, timeStr = null;
        if (date.isPresent()) {
            dateStr = DateTimeParserUtil.isoDate(date.get().date());
            conf += date.get().confident() ? 0.3 : 0.15;
        }
        if (time.isPresent()) {
            timeStr = DateTimeParserUtil.isoTime(time.get().time());
            conf += time.get().confident() ? 0.3 : 0.15;
        }
        if (conf > 0.98) conf = 0.98;

        return new NormalizationResponse(new NormalizationResponse.Normalized(dateStr, timeStr, zone.getId()), conf);
    }
}
