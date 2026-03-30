package mainClasses;

import java.util.*;

public class InterpolatingPolynomial extends Polynomial {

    private final TreeMap<Double, Double> interpolationNodes = new TreeMap<>();
    private final List<Double> dividedDifferences = new ArrayList<>();
    private Polynomial basisProduct = new Polynomial(1.0);
    private boolean isDirty = false;

    public InterpolatingPolynomial() {
    }

    public InterpolatingPolynomial(Map<Double, Double> initialPoints) {
        List<Map.Entry<Double, Double>> sortedEntries = new ArrayList<>(initialPoints.entrySet());
        sortedEntries.sort(Comparator.comparing(Map.Entry::getKey));
        for (Map.Entry<Double, Double> entry : sortedEntries) {
            addPoint(entry.getKey(), entry.getValue());
        }
    }

    public Map<Double, Double> getPoints() {
        return new TreeMap<>(interpolationNodes);
    }

    public void addPoint(double x, double y) {
        if (interpolationNodes.containsKey(x)) {
            throw new IllegalArgumentException("Точка с x = " + x + " уже существует");
        }

        if (interpolationNodes.isEmpty() || x > interpolationNodes.lastKey()) {
            interpolationNodes.put(x, y);

            if (interpolationNodes.size() == 1) {
                dividedDifferences.add(y);
                coeffs.clear();
                coeffs.put(0, y);
                isDirty = false;
                return;
            }

            double nextCoefficient = y;
            int coeffIndex = 0;
            for (double nodeX : interpolationNodes.headMap(x).keySet()) {
                nextCoefficient = (nextCoefficient - dividedDifferences.get(coeffIndex)) / (x - nodeX);
                coeffIndex++;
            }

            dividedDifferences.add(nextCoefficient);

            Double previousNodeX = interpolationNodes.lowerKey(x);
            Polynomial linearFactor = new Polynomial(-previousNodeX, 1.0);
            basisProduct = basisProduct.times(linearFactor);

            Polynomial incrementalTerm = basisProduct.times(nextCoefficient);
            Polynomial updatedPolynomial = new Polynomial(coeffs);
            updatedPolynomial = updatedPolynomial.plus(incrementalTerm);

            coeffs.clear();
            coeffs.putAll(updatedPolynomial.coeffs);
            isDirty = false;
        } else {
            interpolationNodes.put(x, y);
            isDirty = true;
        }
    }

    public boolean removePoint(double x) {
        if (interpolationNodes.remove(x) != null) {
            isDirty = true;
            return true;
        }
        return false;
    }

    @Override
    public double calc(double x) {
        ensurePolynomialIsBuilt();
        return super.calc(x);
    }

    @Override
    public Map<Integer, Double> getCoeffs() {
        ensurePolynomialIsBuilt();
        return super.getCoeffs();
    }

    @Override
    public int degree() {
        ensurePolynomialIsBuilt();
        return super.degree();
    }

    private void ensurePolynomialIsBuilt() {
        if (isDirty) {
            rebuildNewtonPolynomial();
            isDirty = false;
        }
    }

    private Double[] computeDividedDifferencesTable() {
        List<Double> nodeXValues = new ArrayList<>(interpolationNodes.keySet());
        Double[] dividedDiffsTable = new Double[nodeXValues.size()];

        for (int i = 0; i < nodeXValues.size(); i++) {
            dividedDiffsTable[i] = interpolationNodes.get(nodeXValues.get(i));
        }

        for (int order = 1; order < nodeXValues.size(); order++) {
            for (int k = nodeXValues.size() - 1; k >= order; k--) {
                dividedDiffsTable[k] = (dividedDiffsTable[k] - dividedDiffsTable[k - 1])
                        / (nodeXValues.get(k) - nodeXValues.get(k - order));
            }
        }

        return dividedDiffsTable;
    }

    private void rebuildNewtonPolynomial() {
        if (interpolationNodes.isEmpty()) {
            coeffs.clear();
            coeffs.put(0, 0.0);
            dividedDifferences.clear();
            basisProduct = new Polynomial(1.0);
            return;
        }

        dividedDifferences.clear();
        basisProduct = new Polynomial(1.0);

        Double[] dividedDiffs = computeDividedDifferencesTable();

        Polynomial resultPolynomial = new Polynomial(dividedDiffs[0]);
        Polynomial currentBasisTerm = new Polynomial(1.0);

        List<Double> nodeXValues = new ArrayList<>(interpolationNodes.keySet());

        for (int k = 1; k < nodeXValues.size(); k++) {
            currentBasisTerm = currentBasisTerm.times(new Polynomial(-nodeXValues.get(k - 1), 1.0));
            resultPolynomial = resultPolynomial.plus(currentBasisTerm.times(dividedDiffs[k]));
        }

        coeffs.clear();
        coeffs.putAll(resultPolynomial.coeffs);

        dividedDifferences.addAll(Arrays.asList(dividedDiffs));
        basisProduct = currentBasisTerm;
    }
}