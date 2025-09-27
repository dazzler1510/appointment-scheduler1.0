package com.example.appointmentscheduler.util;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.AbstractMap;
import java.util.regex.Pattern;

public class DepartmentMapper {

	private static final List<Map.Entry<Pattern, String>> RULES = List.of(
			entry("(?i)\\b(dentist|dental|dentistry)\\b", "Dentistry"),
			entry("(?i)\\b(cardio|cardiology|cardiologist)\\b", "Cardiology"),
			entry("(?i)\\b(derma|dermatology|dermatologist|skin)\\b", "Dermatology"),
			entry("(?i)\\b(eye|ophthalmology|ophthalmologist)\\b", "Ophthalmology"),
			entry("(?i)\\b(pediatric|pediatrics|child)\\b", "Pediatrics"),
			entry("(?i)\\b(gyne|gynecology|gynecologist|gynaecology|obgyn)\\b", "Gynecology"),
			entry("(?i)\\b(ortho|orthopedics?|orthopaedics?)\\b", "Orthopedics"),
			entry("(?i)\\b(neuro|neurology|neurologist)\\b", "Neurology"),
			entry("(?i)\\b(general\\s+physician|physician|gp)\\b", "General Physician"),
			entry("(?i)\\b(ent|ear|nose|throat)\\b", "ENT"));

	private static Map.Entry<Pattern, String> entry(String regex, String canonical) {
		return new AbstractMap.SimpleEntry<>(Pattern.compile(regex), canonical);
	}

	/** Returns canonical department (e.g., "Dentistry") or null if none. */
	public static String map(String text) {
		if (text == null || text.isBlank())
			return null;
		String lc = text.toLowerCase(Locale.ROOT);
		for (var rule : RULES) {
			if (rule.getKey().matcher(lc).find())
				return rule.getValue();
		}
		return null;
	}
}
