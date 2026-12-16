package com.uep.sors.validation;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Official UEP degree programs, grouped by college, as listed on
 * https://uep.edu.ph/academics/degree-programs/ (read 2026-12-16). Programs offered only at the
 * Laoang or Pedro Rebadulla Memorial (Catubig) campus are placed under their college.
 * The sign-up and PIO forms load this list from GET /api/programs, and the server accepts
 * only these names, so the two can never disagree.
 */
public final class UepPrograms {

    public static final Map<String, List<String>> BY_COLLEGE = build();

    private static final Set<String> ALL = BY_COLLEGE.values().stream()
            .flatMap(List::stream).collect(Collectors.toUnmodifiableSet());

    private UepPrograms() { }

    public static boolean isOfficial(String program) {
        return program != null && ALL.contains(program.trim());
    }

    private static Map<String, List<String>> build() {
        Map<String, List<String>> m = new LinkedHashMap<>();
        m.put("College of Agriculture, Fisheries, and Natural Resources", List.of(
                "Bachelor of Science in Agribusiness",
                "Bachelor of Science in Agriculture",
                "Bachelor of Science in Agriculture major in Agricultural Economics",
                "Bachelor of Science in Agriculture major in Animal Science",
                "Bachelor of Science in Agriculture major in Crop Protection",
                "Bachelor of Science in Fisheries",
                "Bachelor of Science in Forestry"));
        m.put("College of Arts and Communication", List.of(
                "Bachelor of Arts in English Language Studies",
                "Bachelor of Arts in Literature and Cultural Studies",
                "Bachelor of Arts major in Political Science",
                "Bachelor of Arts major in Public Administration",
                "Bachelor of Arts major in Sociology",
                "Bachelor of Science in Community Development",
                "Bachelor of Science in Criminology",
                "Bachelor of Science in Development Communication"));
        m.put("College of Business Administration", List.of(
                "Bachelor of Science in Accountancy",
                "Bachelor of Science in Business Administration major in Business Economics",
                "Bachelor of Science in Business Administration major in Human Resources Management",
                "Bachelor of Science in Business Administration major in Marketing Management",
                "Bachelor of Science in Business Economics",
                "Bachelor of Science in Entrepreneurship",
                "Bachelor of Science in Hospitality Management"));
        m.put("College of Education", List.of(
                "Bachelor of Elementary Education",
                "Bachelor of Secondary Education major in English",
                "Bachelor of Secondary Education major in Filipino",
                "Bachelor of Secondary Education major in Mathematics",
                "Bachelor of Secondary Education major in Science",
                "Bachelor of Secondary Education major in Social Studies",
                "Bachelor of Secondary Education major in Values Education",
                "Bachelor of Elementary Technology and Livelihood Education major in Agri-Fishery Arts",
                "Bachelor of Elementary Technology and Livelihood Education major in Home Economics",
                "Bachelor of Elementary Technology and Livelihood Education major in Industrial Arts",
                "Bachelor of Technology and Livelihood Education major in Agrifishery Arts",
                "Bachelor of Technical Vocational Teacher Education"));
        m.put("College of Engineering", List.of(
                "Bachelor of Science in Agricultural and Biosystems Engineering",
                "Bachelor of Science in Civil Engineering",
                "Bachelor of Science in Electrical Engineering",
                "Bachelor of Science in Mechanical Engineering",
                "Bachelor of Engineering Technology major in Automotive Technology",
                "Bachelor of Engineering Technology major in Electrical Engineering",
                "Bachelor of Engineering Technology major in Electrical Technology"));
        m.put("College of Law", List.of(
                "Bachelor of Laws"));
        m.put("College of Nursing and Allied Health Sciences", List.of(
                "Bachelor of Science in Nursing",
                "Bachelor of Science in Radiologic Technology"));
        m.put("College of Science", List.of(
                "Bachelor of Science in Biology",
                "Bachelor of Science in Chemistry",
                "Bachelor of Science in Environmental Science",
                "Bachelor of Science in Information Technology",
                "Bachelor of Science in Marine Biology",
                "Bachelor of Science in Mathematics"));
        m.put("College of Veterinary Medicine", List.of(
                "Bachelor of Science in Meat Technology",
                "Doctor of Veterinary Medicine"));
        return java.util.Collections.unmodifiableMap(m);
    }
}
