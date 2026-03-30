package test.polynomial;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import mainClasses.Polynomial;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
class PolynomialTest {

    private Polynomial p0;
    private Polynomial p1;
    private Polynomial p2;

    @BeforeEach
    void setUp() {
        p0 = new Polynomial();
        p1 = new Polynomial(1, 2, 3);
        p2 = new Polynomial(4, 5, 6);
    }

    @Test
    @DisplayName("Тест конструкторов")
    void testConstructors() {
        Polynomial p0 = new Polynomial();
        assertEquals(new Polynomial(0.0), p0);

        Polynomial p = new Polynomial(1, 2, 3);
        assertEquals(new Polynomial(1, 2, 3), p);

        Polynomial p1 = new Polynomial(1, 2, 3, 0.0);
        assertEquals(new Polynomial(1, 2, 3), p1);

        Polynomial fromList = new Polynomial(List.of(1.0, 2.0, 3.0));
        assertEquals(new Polynomial(1.0, 2.0, 3.0), fromList);

        Map<Integer, Double> map = new TreeMap<>();
        map.put(0, 1.0);
        map.put(1, 2.0);
        map.put(2, 3.0);
        Polynomial fromMap = new Polynomial(map);
        assertEquals(new Polynomial(1, 2, 3), fromMap);
    }

    @Test
    @DisplayName("Тест получить коэфиценты")
    void testGetCoeffs() {
        Map<Integer, Double> coeffs = p1.getCoeffs();
        coeffs.put(5, 10.0);
        assertFalse(p1.getCoeffs().containsKey(5));
    }

    @Test
    @DisplayName("Тест вывода toString()")
    void testToString() {
        Polynomial p1 = new Polynomial(1, 2, 3);
        assertEquals("3.0x^2+2.0x+1.0", p1.toString());

        Polynomial p0 = new Polynomial();
        assertEquals("0.0", p0.toString());

        Polynomial negative = new Polynomial(-1, -2, -3);
        assertEquals("-3.0x^2-2.0x-1.0", negative.toString());

        Polynomial constant = new Polynomial(5.0);
        assertEquals("5.0", constant.toString());

        Polynomial constantOne = new Polynomial(1.0);
        assertEquals("1.0", constantOne.toString());

        Polynomial justX = new Polynomial(0, 1);
        assertEquals("x", justX.toString());

        Polynomial justMinusX = new Polynomial(0, -1);
        assertEquals("-x", justMinusX.toString());
    }

    @Test
    @DisplayName("Тест equals")
    void testEquals() {
        Polynomial p1copy = new Polynomial(1, 2, 3);
        Polynomial pDif = new Polynomial(1, 2, 4);

        assertEquals(p1, p1);
        assertNotEquals(p1, 4);
        assertEquals(p1, p1copy);
        assertNotEquals(p1, pDif);
        assertNotEquals(p1, null);
    }

    @Test
    @DisplayName("Тест hashCode ")
    void testHashCode() {
        Polynomial p1copy = new Polynomial(1, 2, 3);
        Polynomial pDif = new Polynomial(1, 2, 4);

        assertEquals(p1.hashCode(), p1copy.hashCode());
        assertNotEquals(p1.hashCode(), pDif.hashCode());
    }

    @Test
    @DisplayName("Тест степень")
    void testDegree() {
        assertEquals(2, p1.degree());
        assertEquals(0, p0.degree());
    }

    @Test
    @DisplayName("Тест сложение")
    void testPlus() {
        Polynomial sum = p1.plus(p2);
        assertEquals(new Polynomial(5.0, 7.0, 9.0), sum);

        assertEquals(p1, p1.plus(p0));

        Polynomial p3 = new Polynomial(1, 2);
        Polynomial sum2 = p1.plus(p3);
        assertEquals(new Polynomial(2.0, 4.0, 3.0), sum2);
    }

    @Test
    @DisplayName("Тест вычитание")
    void testMinus() {
        Polynomial diff = p1.minus(p2);
        assertEquals(new Polynomial(-3.0, -3.0, -3.0), diff);

        assertEquals(p1, p1.minus(p0));

        assertEquals(new Polynomial(), p1.minus(p1));
    }

    @Test
    @DisplayName("Тест умножения полиномов")
    void testTimesPolynomial() {
        Polynomial p1 = new Polynomial(1, 1);
        Polynomial p2 = new Polynomial(1, 1);
        Polynomial product = p1.times(p2);

        assertEquals(new Polynomial(1.0, 2.0, 1.0), product);

        assertEquals(new Polynomial(), p1.times(p0));
    }

    @Test
    @DisplayName("Тест умножения (double)")
    void testTimesDouble() {
        Polynomial scaled = p1.times(2.0);
        assertEquals(new Polynomial(2.0, 4.0, 6.0), scaled);

        assertEquals(new Polynomial(), p1.times(0.0));
    }

    @ParameterizedTest
    @DisplayName("Деление полинома на число")
    @MethodSource("divArgGenerator")
    void testDiv(double[] coeffs, double divisor, Polynomial expected) {
        Polynomial p = new Polynomial(coeffs);

        if (divisor == 0.0) {
            assertThrows(ArithmeticException.class, () -> p.div(divisor));
        } else {
            Polynomial divided = p.div(divisor);
            assertEquals(expected, divided);
        }
    }

    static Stream<Arguments> divArgGenerator() {
        return Stream.of(

                Arguments.of(new double[]{2, 4, 6}, 2.0, new Polynomial(1.0, 2.0, 3.0)),
                Arguments.of(new double[]{1, 1, 1}, 1.0, new Polynomial(1.0, 1.0, 1.0)),
                Arguments.of(new double[]{0, 0, 5}, 5.0, new Polynomial(0.0, 0.0, 1.0)),

                Arguments.of(new double[]{2, -4, 6}, -2.0, new Polynomial(-1.0, 2.0, -3.0)),

                Arguments.of(new double[]{1, 2, 3}, 0.0, null),
                Arguments.of(new double[]{0, 0, 0}, 0.0, null)
        );
    }

    @ParameterizedTest
    @DisplayName("Тест вычисление точки")
    @CsvSource({
            "0, 1",
            "1, 6",
            "2, 17",
            "3, 34"
    })
    void testCalc(double x, double expected) {
        Polynomial p = new Polynomial(1, 2, 3);
        assertEquals(expected, p.calc(x), 1e-10);
    }

    @Test
    @DisplayName("Тест фильтра Coeffs")
    void testFilterCoeffs() {
        Map<Integer, Double> map = new TreeMap<>();
        map.put(0, 1.0);
        map.put(1, 0.0);
        map.put(2, 2.0);
        map.put(3, 0.0);

        Polynomial p = new Polynomial(map);
        assertEquals(2, p.getCoeffs().size());
        assertFalse(p.getCoeffs().containsKey(1));
        assertFalse(p.getCoeffs().containsKey(3));
    }
}