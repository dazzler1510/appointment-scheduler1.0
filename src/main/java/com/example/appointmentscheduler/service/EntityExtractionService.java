package com.example.appointmentscheduler.service;

import com.example.appointmentscheduler.dto.EntitiesResponse;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.example.appointmentscheduler.util.DepartmentMapper;
import com.example.appointmentscheduler.util.TextCleanup;
import org.springframework.stereotype.Service;

@Service
public class EntityExtractionService {

	private static final Pattern DATE_PHRASE = Pattern
			.compile("(?i)\\b(?:next\\s+\\w+|this\\s+\\w+|tomorrow|today|day\\s+after\\s+tomorrow|"
					+ "\\d{1,2}[/-]\\d{1,2}(?:[/-]\\d{2,4})?|" + "\\d{4}-\\d{1,2}-\\d{1,2}|"
					+ "\\d{1,2}\\s+[A-Za-z]{3,9}\\s*\\d{0,4}|" + "[A-Za-z]{3,9}\\s+\\d{1,2}\\s*(?:,\\s*\\d{4})?|"
					+ "monday|tuesday|wednesday|thursday|friday|saturday|sunday)\\b");

	private static final Pattern TIME_PHRASE = Pattern
			.compile("(?i)\\b(?:1?\\d(?::[0-5]\\d)?\\s*(?:a\\.?m\\.?|p\\.?m\\.?)|"
					+ "[01]?\\d:[0-5]\\d|2[0-3]:[0-5]\\d|" + "@\\s*\\d{1,2}(?::\\d{2})?)\\b");

	public EntitiesResponse extract(String raw) {
		if (raw == null)
			raw = "";
		String cleaned = TextCleanup.normalizeSpelling(raw);
		Map<String, String> ents = new HashMap<>();

		Matcher d = DATE_PHRASE.matcher(cleaned);
		if (d.find()) {
			ents.put("date_phrase", d.group().trim());
		}
		Matcher t = TIME_PHRASE.matcher(cleaned);
		if (t.find()) {
			String v = t.group().trim().replaceAll("(?i)^@\s*", "");
			ents.put("time_phrase", v);
		}

		String department = DepartmentMapper.map(cleaned);
		if (department != null) {
			ents.put("department", department.toLowerCase(Locale.ROOT).contains("dentistry") ? "dentist"
					: department.toLowerCase(Locale.ROOT));
		} else {
			// try to find department word for raw echo
			String[] depts = { "dentist", "dental", "cardio", "derma", "skin", "eye", "ent", "gyne", "ortho", "neuro",
					"physician", "general physician", "pediatric" };
			for (String k : depts) {
				if (cleaned.toLowerCase(Locale.ROOT).contains(k)) {
					ents.put("department", k);
					break;
				}
			}
		}

		double conf = 0.6;
		if (ents.containsKey("date_phrase"))
			conf += 0.15;
		if (ents.containsKey("time_phrase"))
			conf += 0.15;
		if (ents.containsKey("department"))
			conf += 0.1;
		if (conf > 0.95)
			conf = 0.95;
		return new EntitiesResponse(ents, conf);
	}
}
