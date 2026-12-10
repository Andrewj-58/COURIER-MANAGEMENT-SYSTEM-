package com.courier.util;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** Server-side validation rules (mirrors the JavaScript rules in assets/js/app.js). */
public final class Validator {
    private static final Pattern NAME     = Pattern.compile("^[A-Za-z][A-Za-z .'-]{1,59}$");
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_]{4,20}$");
    private static final Pattern EMAIL    = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE    = Pattern.compile("^[6-9][0-9]{9}$");
    private static final Pattern PINCODE  = Pattern.compile("^[1-9][0-9]{5}$");
    private static final Pattern CITY     = Pattern.compile("^[A-Za-z][A-Za-z .'-]{1,39}$");
    public static final Pattern TRACKING  = Pattern.compile("^CMS[0-9]{10}$");

    public static final Set<String> SERVICES = Set.of("STANDARD", "EXPRESS", "OVERNIGHT");
    public static final Set<String> PACKAGE_TYPES = Set.of("DOCUMENT", "PARCEL", "FRAGILE", "ELECTRONICS", "CLOTHING");

    /** Form fields of the booking form, in order. */
    public static final String[] BOOKING_FIELDS = {
        "senderName", "senderPhone", "senderAddress", "senderCity", "senderPincode",
        "receiverName", "receiverPhone", "receiverAddress", "receiverCity", "receiverPincode",
        "packageType", "weight", "serviceType", "description"
    };

    private Validator() { }

    public static String trim(String s) { return s == null ? "" : s.trim(); }
    public static boolean isName(String s)     { return NAME.matcher(s).matches(); }
    public static boolean isUsername(String s) { return USERNAME.matcher(s).matches(); }
    public static boolean isEmail(String s)    { return s.length() <= 100 && EMAIL.matcher(s).matches(); }
    public static boolean isPhone(String s)    { return PHONE.matcher(s).matches(); }
    public static boolean isPincode(String s)  { return PINCODE.matcher(s).matches(); }
    public static boolean isCity(String s)     { return CITY.matcher(s).matches(); }

    public static boolean isStrongPassword(String s) {
        return s != null && s.length() >= 8 && s.length() <= 64
                && s.chars().anyMatch(Character::isUpperCase)
                && s.chars().anyMatch(Character::isLowerCase)
                && s.chars().anyMatch(Character::isDigit)
                && s.chars().anyMatch(ch -> !Character.isLetterOrDigit(ch));
    }

    /** @return weight between 0.1 and 50 kg, or null if invalid. */
    public static BigDecimal parseWeight(String s) {
        try {
            BigDecimal w = new BigDecimal(s);
            if (w.compareTo(new BigDecimal("0.1")) < 0 || w.compareTo(new BigDecimal("50")) > 0) return null;
            if (w.scale() > 2) return null;
            return w;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static void validateRegistration(Map<String, String> v, Map<String, String> errors) {
        if (!isName(v.get("fullName")))
            errors.put("fullName", "Enter your name using 2-60 letters.");
        if (!isEmail(v.get("email")))
            errors.put("email", "Enter a valid email address, like name@example.com.");
        if (!isUsername(v.get("username")))
            errors.put("username", "Use 4-20 letters, numbers or underscores.");
        if (!isPhone(v.get("phone")))
            errors.put("phone", "Enter a 10-digit mobile number starting with 6-9.");
        if (!isStrongPassword(v.get("password")))
            errors.put("password", "Use 8+ characters with upper and lower case letters, a number and a symbol.");
        else if (!v.get("password").equals(v.get("confirm")))
            errors.put("confirm", "The passwords do not match.");
    }

    public static void validateBooking(Map<String, String> v, Map<String, String> errors) {
        for (String side : new String[] {"sender", "receiver"}) {
            if (!isName(v.get(side + "Name")))       errors.put(side + "Name", "Enter the " + side + "'s name using 2-60 letters.");
            if (!isPhone(v.get(side + "Phone")))     errors.put(side + "Phone", "Enter a 10-digit mobile number starting with 6-9.");
            String a = v.get(side + "Address");
            if (a.length() < 5 || a.length() > 200)  errors.put(side + "Address", "Enter an address of 5-200 characters.");
            if (!isCity(v.get(side + "City")))       errors.put(side + "City", "Enter a valid city name.");
            if (!isPincode(v.get(side + "Pincode"))) errors.put(side + "Pincode", "Enter a 6-digit PIN code.");
        }
        if (!PACKAGE_TYPES.contains(v.get("packageType"))) errors.put("packageType", "Choose a package type.");
        if (!SERVICES.contains(v.get("serviceType")))      errors.put("serviceType", "Choose a delivery speed.");
        if (parseWeight(v.get("weight")) == null)          errors.put("weight", "Enter a weight from 0.1 to 50 kg (max 2 decimals).");
        if (v.get("description").length() > 200)           errors.put("description", "Keep the note under 200 characters.");
    }
}
