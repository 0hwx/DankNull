package p455w0rd.danknull.util;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.Format;

public enum ReadableNumberConverter {

    INSTANCE;

    private static final String[] ENCODED_SUFFIXES = { "K", "M", "B", "T", "Qa", "Qi" };

    private final Format format;

    ReadableNumberConverter() {
        final DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setDecimalSeparator('.');
        final DecimalFormat format = new DecimalFormat(".#;0.#");
        format.setDecimalFormatSymbols(symbols);
        format.setRoundingMode(RoundingMode.DOWN);

        this.format = format;
    }

    public String toSlimReadableForm(final long number) {
        return toReadableFormRestrictedByWidth(number, 3);
    }

    private String toReadableFormRestrictedByWidth(final long number, final int width) {
        assert number >= 0;

        final String numberString = Long.toString(number);
        int numberSize = numberString.length();
        if (numberSize <= width) {
            return numberString;
        }

        long base = number;
        double last = base * 1000;
        int exponent = -1;
        String postFix = "";

        while (numberSize > width) {
            last = base;
            base /= 1000;

            exponent++;

            numberSize = Long.toString(base)
                .length() + 1;
            postFix = ENCODED_SUFFIXES[exponent];
        }

        final String withPrecision = format.format(last / 1000) + postFix;
        final String withoutPrecision = Long.toString(base) + postFix;

        final String slimResult = (withPrecision.length() <= width) ? withPrecision : withoutPrecision;

        assert slimResult.length() <= width;

        return slimResult;
    }

    public String toWideReadableForm(final long number) {
        return toReadableFormRestrictedByWidth(number, 4);
    }

}
