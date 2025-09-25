package edu.ccrm.util;

public class Validator {
    public static boolean emailLooksGood(String e) {
        return e != null && e.contains("@") && e.contains(".");
    }
}
