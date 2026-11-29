import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class CalculatorTCPServer {
    private static final int PORT = 9090;
    private static final DecimalFormat NUMBER_FORMAT = createNumberFormat();

    private static DecimalFormat createNumberFormat() {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        DecimalFormat df = new DecimalFormat("0.##########", symbols);
        df.setGroupingUsed(false);
        return df;
    }

    public static void main(String[] args) {
        System.out.println("Server listening on port " + PORT);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected");
                handleClient(clientSocket);
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    private static void handleClient(Socket clientSocket) {
        Double lastResult = null;

        try (
            Socket socket = clientSocket;
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            String line;
            while ((line = in.readLine()) != null) {
                String trimmed = line.trim();
                if (trimmed.equals("exit")) {
                    System.out.println("Client requested exit. Closing connection.");
                    break;
                }

                System.out.println(line);
                EvaluationOutcome outcome = evaluateExpression(line, lastResult);
                if (outcome.isSuccess()) {
                    lastResult = outcome.getNumericValue();
                }
                out.println(outcome.getResponseText());
            }
        } catch (IOException e) {
            System.err.println("Client connection error: " + e.getMessage());
        }
    }

    private static EvaluationOutcome evaluateExpression(String expression, Double lastResult) {
        if (expression == null || expression.isEmpty()) {
            return EvaluationOutcome.error("Error: Invalid expression");
        }

        String[] parts = expression.split(" ", -1);
        if (parts.length != 3) {
            return EvaluationOutcome.error("Error: Invalid expression");
        }

        String leftToken = parts[0];
        String operator = parts[1];
        String rightToken = parts[2];

        if (leftToken.isEmpty() || rightToken.isEmpty()) {
            return EvaluationOutcome.error("Error: Invalid expression");
        }

        if (!isValidOperator(operator)) {
            return EvaluationOutcome.error("Error: Invalid expression");
        }

        Double leftValue = resolveOperand(leftToken, lastResult);
        if (leftValue == null) {
            if (leftToken.equals("ANS")) {
                return EvaluationOutcome.error("Error: No previous result");
            }
            return EvaluationOutcome.error("Error: Invalid expression");
        }

        Double rightValue = resolveOperand(rightToken, lastResult);
        if (rightValue == null) {
            if (rightToken.equals("ANS")) {
                return EvaluationOutcome.error("Error: No previous result");
            }
            return EvaluationOutcome.error("Error: Invalid expression");
        }

        double result;
        switch (operator) {
            case "+":
                result = leftValue + rightValue;
                break;
            case "-":
                result = leftValue - rightValue;
                break;
            case "*":
                result = leftValue * rightValue;
                break;
            case "/":
                if (rightValue == 0.0) {
                    return EvaluationOutcome.error("Error: Division by zero");
                }
                result = leftValue / rightValue;
                break;
            default:
                return EvaluationOutcome.error("Error: Invalid expression");
        }

        if (Double.isNaN(result) || Double.isInfinite(result)) {
            return EvaluationOutcome.error("Error: Invalid expression");
        }

        if (result == 0.0) {
            result = 0.0;
        }

        return EvaluationOutcome.success(result, NUMBER_FORMAT.format(result));
    }

    private static boolean isValidOperator(String op) {
        return "+".equals(op) || "-".equals(op) || "*".equals(op) || "/".equals(op);
    }

    private static Double resolveOperand(String token, Double lastResult) {
        if ("ANS".equals(token)) {
            return lastResult;
        }
        try {
            double val = Double.parseDouble(token);
            if (Double.isNaN(val) || Double.isInfinite(val)) {
                return null;
            }
            return val;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static class EvaluationOutcome {
        private final boolean success;
        private final double numericValue;
        private final String responseText;

        private EvaluationOutcome(boolean success, double numericValue, String responseText) {
            this.success = success;
            this.numericValue = numericValue;
            this.responseText = responseText;
        }

        static EvaluationOutcome success(double numericValue, String formatted) {
            return new EvaluationOutcome(true, numericValue, formatted);
        }

        static EvaluationOutcome error(String message) {
            return new EvaluationOutcome(false, 0.0, message);
        }

        boolean isSuccess() {
            return success;
        }

        double getNumericValue() {
            return numericValue;
        }

        String getResponseText() {
            return responseText;
        }
    }
}
