package com.sena.moviemobile;

public final class Validation {
    private Validation() {}
    public static boolean validUrl(String value) {
        if (value == null) return false;
        String v = value.trim();
        return (v.startsWith("http://") || v.startsWith("https://"))
                && !v.contains(" ") && v.length() > 9 && !v.contains("@")
                && !v.contains("#") && !v.contains("\\");
    }
    public static boolean validEmail(String value) {
        return value != null && value.trim().matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    }
    public static boolean validPassword(String value) { return value != null && value.length() >= 8 && value.length() <= 72; }
    public static boolean validMovieId(int id) { return id > 0; }
}
