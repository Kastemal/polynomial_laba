import mainClasses.Polynomial;
import mainClasses.InterpolatingPolynomial;
import mainClasses.Lagrange;

import java.util.HashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Polynomial p1 = new Polynomial(1, 2, 3);
        Polynomial p2 = new Polynomial(4, -1, 0, 2);
        Polynomial p3 = new Polynomial(-5);
        Polynomial p0 = new Polynomial();

        System.out.println("p1: " + p1);
        System.out.println("p2: " + p2);
        System.out.println("p3: " + p3);
        System.out.println("p0: " + p0);

        Polynomial sum = p1.plus(p2);
        Polynomial diff = p1.minus(p2);
        Polynomial prod = p1.times(p2);
        Polynomial mulScalar = p1.times(3);
        Polynomial divScalar = p2.div(2);

        System.out.println("\np1 + p2: " + sum);
        System.out.println("p1 - p2: " + diff);
        System.out.println("p1 × p2: " + prod);
        System.out.println("p1 × 3:  " + mulScalar);
        System.out.println("p2 / 2:  " + divScalar);

        System.out.println("\np1(2) = " + p1.calc(2));
        System.out.println("p2(1) = " + p2.calc(1));
        System.out.println("p3(0) = " + p3.calc(0));

        System.out.println("\n=== Интерполяционный полином Ньютона ===\n");

        InterpolatingPolynomial ip = new InterpolatingPolynomial();
        ip.addPoint(-1, 2);
        ip.addPoint(0, 1);
        ip.addPoint(1, 0);
        ip.addPoint(2, 5);

        System.out.println("Точки: " + ip.getPoints());
        System.out.println("Полином: " + ip);
        System.out.println("ip(0.5) = " + ip.calc(0.5));

        ip.addPoint(3, 10);
        System.out.println("\nПосле добавления (3,10):");
        System.out.println("Полином: " + ip);


        System.out.println("\nПосле удаления точки x=1:");
        System.out.println("Полином: " + ip);

        System.out.println("\n=== Полином Лагранжа ===\n");

        Map<Double, Double> pts = new HashMap<>();
        pts.put(0.0, 0.0);
        pts.put(1.0, 1.0);
        pts.put(2.0, 8.0);
        pts.put(4.0, 64.0);


    }
}

