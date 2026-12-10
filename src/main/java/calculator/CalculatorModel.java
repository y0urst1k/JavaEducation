package calculator;

public class CalculatorModel {
    private static final String OPERATORS = "+-*/";
    private static final int MAX_LENGTH = 32;

    public double evaluate(String expr) {
        int[] pos = {0};
        double result = readNumber(expr, pos);
        while (pos[0] < expr.length()) {
            char op = expr.charAt(pos[0]++);
            if (OPERATORS.indexOf(op) < 0)
                throw new NumberFormatException("неизвестный оператор");
            double operand = readNumber(expr, pos);
            if (op == '/' && operand == 0)
                throw new ArithmeticException("деление на ноль");
            result = switch (op) {
                case '+' -> result + operand;
                case '-' -> result - operand;
                case '*' -> result * operand;
                default  -> result / operand;
            };
        }
        return result;
    }

    public boolean isValid(String s) {
        if (s.length() > MAX_LENGTH)
            return false;
        return s.matches("-?(\\d+(\\.\\d*)?|\\.\\d+)?([+\\-*/]-?(\\d+(\\.\\d*)?|\\.\\d+)?)*");
    }

    public String applyOperator(String cur, String op) {
        if (cur.isEmpty())
            return op.equals("-") ? "-" : cur;
        char last = cur.charAt(cur.length() - 1);
        if (OPERATORS.indexOf(last) < 0)
            return cur + op;

        if (op.equals("-") && last != '-')
            return cur + op;
        String base = cur.substring(0, cur.length() - 1);
        if (!base.isEmpty() && OPERATORS.indexOf(base.charAt(base.length() - 1)) >= 0) {
            base = base.substring(0, base.length() - 1);
        }
        if (base.isEmpty())
            return op.equals("-") ? "-" : "";
        return base + op;
    }

    public String format(double v) {
        if (Math.abs(v) < 1e15 && v == (long) v)
            return String.valueOf((long) v);
        return String.valueOf(v);
    }

    public boolean isOperator(char c) { return OPERATORS.indexOf(c) >= 0; }

    private double readNumber(String expr, int[] pos) {
        int start = pos[0];
        if (pos[0] < expr.length() && expr.charAt(pos[0]) == '-')
            pos[0]++;
        while (pos[0] < expr.length() && (Character.isDigit(expr.charAt(pos[0])) || expr.charAt(pos[0]) == '.')) {
            pos[0]++;
        }
        String num = expr.substring(start, pos[0]);
        if (num.isEmpty() || num.equals("-"))
            throw new NumberFormatException("число не найдено");
        return Double.parseDouble(num);
    }
}
