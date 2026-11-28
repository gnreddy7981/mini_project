package com.examreg.util;

import java.util.List;
import java.util.regex.Pattern;

/** Server-side validation rules (mirrors js/validate.js). */
public final class Validator {
    public static final List<String> BRANCHES = List.of("CSE", "IT", "ECE", "EEE", "Mechanical", "Civil");
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern NAME = Pattern.compile("^[\\p{L}][\\p{L} .'-]{1,99}$");
    private static final Pattern COURSE = Pattern.compile("^[\\p{L}0-9][\\p{L}0-9 &.,'()/-]{1,99}$");

    private Validator() {}

    public static String trim(String s) { return s == null ? "" : s.trim(); }

    public static boolean validName(String s) { return s != null && NAME.matcher(s).matches(); }
    public static boolean validEmail(String s) { return s != null && s.length() <= 150 && EMAIL.matcher(s).matches(); }
    public static boolean validCourse(String s) { return s != null && COURSE.matcher(s).matches(); }
    public static boolean validPassword(String s) {
        return s != null && s.length() >= 8 && s.length() <= 72
                && s.chars().anyMatch(Character::isLetter) && s.chars().anyMatch(Character::isDigit);
    }

}
