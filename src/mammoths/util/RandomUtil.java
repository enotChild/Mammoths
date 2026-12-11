package mammoths.util;


import java.util.List;
import java.util.Random;

/**
 * Shared source of randomness (NetLogo: random, random-float, one-of).
 */
public final class RandomUtil {
    private static final Random RND = new Random();

    private RandomUtil() {}

    /** NetLogo "random n": integer 0 .. n-1. */
    public static int nextInt(int n) {return n <= 0 ? 0 : RND.nextInt(n);}

    /** NetLogo "random-float x": double in [0, x). */
    public static double nextFloat(double x) {return RND.nextDouble() * x;}

    /** NetLogo "one-of". */
    public static <T> T oneOf(List<T> list) {return list.get(RND.nextInt(list.size()));}

    public static Random getRandom() {return RND;}
}
