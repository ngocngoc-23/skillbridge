package vn.skillbridge.util;

import java.util.regex.Pattern;

public final class ValidationUtil {
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private ValidationUtil() {}
    public static boolean isEmail(String s) { return s != null && s.length() <= 150 && EMAIL.matcher(s).matches(); }
    /** >= 8 ky tu, co chu hoa, chu thuong, so. */
    public static boolean isStrongPassword(String s) {
        return s != null && s.length() >= 8 && s.length() <= 72
                && s.chars().anyMatch(Character::isUpperCase) && s.chars().anyMatch(Character::isLowerCase)
                && s.chars().anyMatch(Character::isDigit);
    }
    public static String trim(String s) { return s == null ? "" : s.trim(); }
    public static Integer toInt(String s) {
        try { return s == null || s.isBlank() ? null : Integer.valueOf(s.trim()); } catch (NumberFormatException e) { return null; }
    }
}
