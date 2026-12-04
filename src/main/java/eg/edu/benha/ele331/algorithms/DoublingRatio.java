package eg.edu.benha.ele331.algorithms;

/**
 * Static algorithm over our structures; no JavaFX, no file access.
 */
public class DoublingRatio {

    public static double[] compute(long[] timings) {
        double[] ratios = new double[timings.length - 1];
        for (int i = 1; i < timings.length; i++) {
            if (timings[i - 1] == 0) {
                throw new ArithmeticException("Cannot compute ratio with zero timing");
            } else {
                ratios[i - 1] = (double) timings[i] / timings[i - 1];
            }
        }
        return ratios;
    }
}
