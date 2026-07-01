package com.kktdeveloper.unitcoverter;

public class ConverterEngine {

    // ─── LENGTH ────────────────────────────────────────────────────────────────
    // All values converted through Meters as base unit

    public static final String[] LENGTH_UNITS = {
            "Millimeter (mm)", "Centimeter (cm)", "Meter (m)",
            "Kilometer (km)", "Inch (in)", "Foot (ft)",
            "Yard (yd)", "Mile (mi)"
    };

    // Conversion factor: 1 unit = X meters
    private static final double[] LENGTH_TO_METER = {
            0.001,          // mm
            0.01,           // cm
            1.0,            // m
            1000.0,         // km
            0.0254,         // inch
            0.3048,         // ft
            0.9144,         // yard
            1609.344        // mile
    };

    public static double convertLength(double value, int fromIndex, int toIndex) {
        double inMeters = value * LENGTH_TO_METER[fromIndex];
        return inMeters / LENGTH_TO_METER[toIndex];
    }

    // ─── WEIGHT ────────────────────────────────────────────────────────────────
    // All values converted through Grams as base unit

    public static final String[] WEIGHT_UNITS = {
            "Milligram (mg)", "Gram (g)", "Kilogram (kg)",
            "Metric Ton (t)", "Ounce (oz)", "Pound (lb)"
    };

    // Conversion factor: 1 unit = X grams
    private static final double[] WEIGHT_TO_GRAM = {
            0.001,          // mg
            1.0,            // g
            1000.0,         // kg
            1_000_000.0,    // metric ton
            28.3495,        // oz
            453.592         // lb
    };

    public static double convertWeight(double value, int fromIndex, int toIndex) {
        double inGrams = value * WEIGHT_TO_GRAM[fromIndex];
        return inGrams / WEIGHT_TO_GRAM[toIndex];
    }

    // ─── TEMPERATURE ───────────────────────────────────────────────────────────

    public static final String[] TEMP_UNITS = {
            "Celsius (°C)", "Fahrenheit (°F)", "Kelvin (K)"
    };

    // 0=Celsius, 1=Fahrenheit, 2=Kelvin
    public static double convertTemperature(double value, int fromIndex, int toIndex) {
        if (fromIndex == toIndex) return value;

        // Convert to Celsius first
        double celsius;
        switch (fromIndex) {
            case 0: celsius = value; break;                    // C → C
            case 1: celsius = (value - 32) * 5.0 / 9.0; break; // F → C
            case 2: celsius = value - 273.15; break;           // K → C
            default: celsius = value;
        }

        // Convert from Celsius to target
        switch (toIndex) {
            case 0: return celsius;                            // C
            case 1: return celsius * 9.0 / 5.0 + 32;          // F
            case 2: return celsius + 273.15;                   // K
            default: return celsius;
        }
    }

    // ─── FORMULA STRING ────────────────────────────────────────────────────────

    public static String getFormula(UnitCategory category, int fromIndex, int toIndex,
                                    double inputValue, double result) {
        String[] units;
        switch (category) {
            case LENGTH: units = LENGTH_UNITS; break;
            case WEIGHT: units = WEIGHT_UNITS; break;
            case TEMPERATURE: units = TEMP_UNITS; break;
            default: return "";
        }

        String fromShort = extractShortUnit(units[fromIndex]);
        String toShort   = extractShortUnit(units[toIndex]);

        return String.format("%.4g %s  =  %.4g %s", inputValue, fromShort, result, toShort);
    }

    private static String extractShortUnit(String unitLabel) {
        // Extract the part inside parentheses, e.g. "Meter (m)" → "m"
        int start = unitLabel.indexOf('(');
        int end   = unitLabel.indexOf(')');
        if (start != -1 && end != -1 && end > start) {
            return unitLabel.substring(start + 1, end);
        }
        return unitLabel;
    }
}