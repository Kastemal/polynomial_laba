package test.polynomial;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import mainClasses.InterpolatingPolynomial;
import mainClasses.Polynomial;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class InterpolatingPolynomialTest {

    private InterpolatingPolynomial ip;
    private Map<Double, Double> testNodes;

    @BeforeEach
    void setUp() {
        testNodes = new HashMap<>();
        testNodes.put(0.0, 1.0);
        testNodes.put(1.0, 2.0);
        testNodes.put(2.0, 3.0);
        ip = new InterpolatingPolynomial(testNodes);
    }

    @Test
    @DisplayName("Тест пустого конструктора")
    void testEmptyConstructor() {
        InterpolatingPolynomial empty = new InterpolatingPolynomial();
        assertNotNull(empty);
        assertEquals(0, empty.getPoints().size());
        assertEquals(new Polynomial(0.0), empty);
    }

    @Test
    @DisplayName("Тест конструктора с начальными точками")
    void testConstructorWithInitialPoints() {
        Map<Double, Double> map = new TreeMap<>();
        map.put(0.0, 0.0);
        map.put(1.0, 1.0);

        InterpolatingPolynomial ip = new InterpolatingPolynomial(map);
        assertEquals(new Polynomial(0.0, 1.0), ip);
        assertEquals(2, ip.getPoints().size());
    }

    @Test
    @DisplayName("Тест конструктора с неупорядоченными точками")
    void testConstructorWithUnorderedPoints() {
        Map<Double, Double> unordered = new HashMap<>();
        unordered.put(2.0, 4.0);
        unordered.put(0.0, 0.0);
        unordered.put(1.0, 1.0);

        InterpolatingPolynomial ip = new InterpolatingPolynomial(unordered);
        assertEquals(new Polynomial(0.0, 0.0, 1.0), ip);
    }


    @Test
    @DisplayName("Тест getPoints - возврат защитной копии")
    void testGetPointsReturnsDefensiveCopy() {
        Map<Double, Double> pointsCopy = ip.getPoints();
        pointsCopy.put(3.0, 4.0);
        assertFalse(ip.getPoints().containsKey(3.0));
        assertEquals(3, ip.getPoints().size());
    }

    @Test
    @DisplayName("Тест getPoints - корректность содержимого")
    void testGetPointsContent() {
        Map<Double, Double> retrieved = ip.getPoints();
        assertTrue(retrieved.containsKey(0.0));
        assertTrue(retrieved.containsKey(1.0));
        assertTrue(retrieved.containsKey(2.0));
        assertEquals(1.0, retrieved.get(0.0));
        assertEquals(2.0, retrieved.get(1.0));
        assertEquals(3.0, retrieved.get(2.0));
    }


    @Test
    @DisplayName("Тест addPoint - добавление в конец (инкрементально)")
    void testAddPointToEndIncremental() {
        ip.addPoint(3.0, 4.0);
        assertTrue(ip.getPoints().containsKey(3.0));
        assertEquals(4.0, ip.getPoints().get(3.0));
        assertEquals(4, ip.getPoints().size());
        assertEquals(new Polynomial(1.0, 1.0), ip);
    }

    @Test
    @DisplayName("Тест addPoint - добавление в середину (полный пересчёт)")
    void testAddPointToMiddleRebuild() {
        ip.addPoint(1.5, 2.5);
        assertTrue(ip.getPoints().containsKey(1.5));
        assertEquals(2.5, ip.getPoints().get(1.5));
        assertEquals(4, ip.getPoints().size());
    }

    @Test
    @DisplayName("Тест addPoint - исключение при дубликате x")
    void testAddPointDuplicateXThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            ip.addPoint(1.0, 5.0);
        });
    }

    @Test
    @DisplayName("Тест addPoint - сообщение об ошибке содержит значение x")
    void testAddPointDuplicateXErrorMessage() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            ip.addPoint(1.0, 5.0);
        });
        assertTrue(ex.getMessage().contains("1.0"));
    }

    @Test
    @DisplayName("Тест addPoint - добавление первой точки в пустой полином")
    void testAddPointToEmptyPolynomial() {
        InterpolatingPolynomial empty = new InterpolatingPolynomial();
        empty.addPoint(0.0, 5.0);
        assertEquals(1, empty.getPoints().size());
        assertEquals(new Polynomial(5.0), empty);
    }


    @Test
    @DisplayName("Тест removePoint - успешное удаление существующей точки")
    void testRemovePointExistingReturnsTrue() {
        boolean removed = ip.removePoint(1.0);
        assertTrue(removed);
        assertFalse(ip.getPoints().containsKey(1.0));
        assertEquals(2, ip.getPoints().size());
    }

    @Test
    @DisplayName("Тест removePoint - удаление несуществующей точки")
    void testRemovePointNonExistingReturnsFalse() {
        boolean removed = ip.removePoint(99.0);
        assertFalse(removed);
        assertEquals(3, ip.getPoints().size());
    }

    @Test
    @DisplayName("Тест removePoint - удаление последней точки")
    void testRemovePointLastOne() {
        InterpolatingPolynomial single = new InterpolatingPolynomial();
        single.addPoint(0.0, 5.0);
        single.removePoint(0.0);
        assertEquals(0, single.getPoints().size());
        assertEquals(new Polynomial(0.0), single);
    }

    @Test
    @DisplayName("Тест removePoint - пересчёт после удаления")
    void testRemovePointRecalculatesPolynomial() {
        Map<Double, Double> quadPoints = new HashMap<>();
        quadPoints.put(0.0, 0.0);
        quadPoints.put(1.0, 1.0);
        quadPoints.put(2.0, 4.0);
        InterpolatingPolynomial ipQuad = new InterpolatingPolynomial(quadPoints);

        ipQuad.removePoint(2.0);
        assertEquals(new Polynomial(0.0, 1.0), ipQuad);
    }

    // ==================== ИНТЕРПОЛЯЦИЯ ====================

    @Test
    @DisplayName("Тест интерполяции - одна точка (константа)")
    void testInterpolationSinglePoint() {
        Map<Double, Double> singlePoint = new HashMap<>();
        singlePoint.put(0.0, 5.0);
        InterpolatingPolynomial ipSingle = new InterpolatingPolynomial(singlePoint);
        assertEquals(new Polynomial(5.0), ipSingle);
    }

    @Test
    @DisplayName("Тест интерполяции - две точки (линейная)")
    void testInterpolationTwoPoints() {
        Map<Double, Double> twoPoints = new HashMap<>();
        twoPoints.put(0.0, 0.0);
        twoPoints.put(1.0, 1.0);
        InterpolatingPolynomial ipLinear = new InterpolatingPolynomial(twoPoints);
        assertEquals(new Polynomial(0.0, 1.0), ipLinear);
    }

    @Test
    @DisplayName("Тест интерполяции - три точки на прямой")
    void testInterpolationThreePointsLinear() {
        Map<Double, Double> points = new HashMap<>();
        points.put(0.0, 1.0);
        points.put(1.0, 2.0);
        points.put(2.0, 3.0);
        InterpolatingPolynomial ip = new InterpolatingPolynomial(points);
        assertEquals(new Polynomial(1.0, 1.0), ip);
    }

    @ParameterizedTest
    @DisplayName("Тест интерполяции - различные функции (параметризованный)")
    @MethodSource("interpolationCasesProvider")
    void testInterpolationVariousFunctions(Map<Double, Double> inputPoints, Polynomial expected) {
        InterpolatingPolynomial ipTest = new InterpolatingPolynomial(inputPoints);
        assertEquals(expected, ipTest);
    }

    static Stream<Arguments> interpolationCasesProvider() {
        Map<Double, Double> quadratic1 = new HashMap<>();
        quadratic1.put(0.0, 0.0);
        quadratic1.put(1.0, 1.0);
        quadratic1.put(2.0, 4.0);

        Map<Double, Double> quadratic2 = new HashMap<>();
        quadratic2.put(-1.0, 1.0);
        quadratic2.put(0.0, 0.0);
        quadratic2.put(1.0, 1.0);

        Map<Double, Double> cubic = new HashMap<>();
        cubic.put(0.0, 0.0);
        cubic.put(1.0, 1.0);
        cubic.put(2.0, 8.0);
        cubic.put(3.0, 27.0);

        return Stream.of(
                Arguments.of(quadratic1, new Polynomial(0.0, 0.0, 1.0)),
                Arguments.of(quadratic2, new Polynomial(0.0, 0.0, 1.0)),
                Arguments.of(cubic, new Polynomial(0.0, 0.0, 0.0, 1.0))
        );
    }


    @ParameterizedTest
    @DisplayName("Тест значений полинома в узлах интерполяции")
    @MethodSource("nodeValueProvider")
    void testInvokeAtNodes(double x, double expectedY) {
        double actualY = ip.calc(x);
        assertEquals(expectedY, actualY, 0.0001);
    }

    static Stream<Arguments> nodeValueProvider() {
        return Stream.of(
                Arguments.of(0.0, 1.0),
                Arguments.of(1.0, 2.0),
                Arguments.of(2.0, 3.0)
        );
    }

    @Test
    @DisplayName("Тест значения полинома между узлами")
    void testInvokeBetweenNodes() {
        double result = ip.calc(0.5);
        assertEquals(1.5, result, 0.0001);
    }


    @Test
    @DisplayName("Тест с отрицательными координатами узлов")
    void testNegativeNodeCoordinates() {
        Map<Double, Double> points = new HashMap<>();
        points.put(-2.0, 4.0);
        points.put(-1.0, 1.0);
        points.put(0.0, 0.0);
        points.put(1.0, 1.0);
        points.put(2.0, 4.0);

        InterpolatingPolynomial ip = new InterpolatingPolynomial(points);
        assertEquals(new Polynomial(0.0, 0.0, 1.0), ip);
    }

    @Test
    @DisplayName("Тест с дробными координатами узлов")
    void testFractionalNodeCoordinates() {
        Map<Double, Double> points = new HashMap<>();
        points.put(0.0, 0.0);
        points.put(0.5, 0.25);
        points.put(1.0, 1.0);

        InterpolatingPolynomial ip = new InterpolatingPolynomial(points);
        assertEquals(new Polynomial(0.0, 0.0, 1.0), ip);
    }

    @Test
    @DisplayName("Тест последовательного добавления и удаления")
    void testSequentialAddAndRemove() {
        InterpolatingPolynomial ip = new InterpolatingPolynomial();
        ip.addPoint(0.0, 0.0);
        ip.addPoint(1.0, 1.0);
        ip.addPoint(2.0, 4.0);

        assertEquals(3, ip.getPoints().size());

        ip.removePoint(1.0);
        assertEquals(2, ip.getPoints().size());

        ip.addPoint(3.0, 9.0);
        assertEquals(3, ip.getPoints().size());
    }

    @Test
    @DisplayName("Тест инкрементального добавления - проверка коэффициентов")
    void testIncrementalAddPreservesCoefficients() {
        Map<Double, Double> points = new HashMap<>();
        points.put(0.0, 0.0);
        points.put(1.0, 1.0);
        InterpolatingPolynomial ip = new InterpolatingPolynomial(points);

        ip.addPoint(2.0, 4.0);

        assertEquals(new Polynomial(0.0, 0.0, 1.0), ip);
        assertEquals(3, ip.getPoints().size());

    }
}