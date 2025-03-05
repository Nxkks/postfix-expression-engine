import java.math.BigInteger;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.Stack;

public class Main {
    private static Map<String, BigInteger> varsValues = new HashMap<>();

    public static void main(String[] args) {
        varsValues.put("x1", new BigInteger("0"));
        varsValues.put("x2", new BigInteger("0"));
        varsValues.put("x3", new BigInteger("0"));
        varsValues.put("x4", new BigInteger("0"));
        varsValues.put("x5", new BigInteger("0"));
        Scanner scanner = new Scanner(System.in);
        String command;
        boolean isRunning = true;
        while (isRunning) {
            System.out.print("> ");
            command = scanner.nextLine();
            if (command.equalsIgnoreCase("quit")) {
                break;
            }
            try {
                CommandType commandType = validateCommand(command);
                executeCommand(command, commandType);
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            } catch (ArithmeticException e){
                System.out.println("Error: деление на 0");
            }
        }
    }

    public static void executeCommand(String command, CommandType type) {
        String[] tokens = command.split(" ");
        switch (type) {
            case ASSIGN -> executeAssign(tokens);
            case CALCULATE -> executeCalculation(tokens);
            case PRINT_VARIABLE -> System.out.println(varsValues.get(tokens[0]));
        }
    }

    public static void executeAssign(String[] tokens) {
        String var = tokens[0];
        BigInteger value = calculate(tokens, 2);
        varsValues.put(var, value);
        System.out.println(value);
    }

    public static void executeCalculation(String[] tokens) {
        BigInteger value = calculate(tokens, 0);
        System.out.println(value);
    }

    public static BigInteger calculate(String[] tokens, int offset) {
        Stack<BigInteger> stack = new Stack<>();
        for (int i = offset; i < tokens.length; i++) {
            String token = tokens[i];
            if (isNumber(token) ) {
                stack.push(new BigInteger(token));
            } else if (isVar(token)) {
                stack.push(varsValues.get(token));
            } else {
                BigInteger b = stack.pop();
                BigInteger a = stack.pop();

                BigInteger result = switch (token) {
                    case "+" -> a.add(b);
                    case "-" -> a.subtract(b);
                    case "*" -> a.multiply(b);
                    case "/" -> a.divide(b);
                    default -> null;
                };
                stack.push(result);
            }
        }
        return stack.pop();
    }

    public static CommandType validateCommand(String command) {
        String[] tokens = command.split(" ");
        CommandType type = CommandType.CALCULATE;
        if (tokens.length > 1 && tokens[1].equalsIgnoreCase("=")) {
            type = CommandType.ASSIGN;
        }
        if(tokens.length == 1){
            type = CommandType.PRINT_VARIABLE;
        }
        switch (type) {
            case ASSIGN -> validateAssign(tokens);
            case CALCULATE -> validateCalc(tokens);
            case PRINT_VARIABLE -> validateVariable(tokens[0]);
        }
        return type;
    }

    public static void validateVariable(String token){
        if(!isVar(token)){
            throw new IllegalArgumentException("Неожиданная переменная " + token);
        }
    }

    public static void validateAssign(String[] tokens) {
        if (tokens.length < 3) {
            throw new IllegalArgumentException("Error: в команде присвоения недостаточно аргументов");
        }
        if (tokens[0].matches("[0-9]*")) {
            throw new IllegalArgumentException("Error: название переменной не может состоять только из цифр");
        }
        for (int i = 2; i < tokens.length; i++) {
            checkAllowToken(tokens[i], i);
        }
        if (tokens.length > 3) {
            checkPostfixSequence(tokens, 2);
        }
    }

    public static void checkPostfixSequence(String[] tokens, int offset) {
        if (tokens.length - offset < 3) {
            throw new IllegalArgumentException("Error: недостаточно аргументов для вычисления выражения");
        }
        if (!isNumber(tokens[offset]) && !isVar(tokens[offset])) {
            throw new IllegalArgumentException("Error: неожиданный токен #" + offset + " '" + tokens[offset] + "'");
        }
        if (!isNumber(tokens[offset + 1]) && !isVar(tokens[offset + 1])) {
            throw new IllegalArgumentException("Error: неожиданный токен #" + (offset + 1) + " '" + tokens[offset + 1] + "'");
        }
        if (!isOperation(tokens[offset + 2])) {
            throw new IllegalArgumentException("Error: неожиданный токен #" + (offset + 2) + " '" + tokens[offset + 1] + "'");
        }
        if (!isOperation(tokens[tokens.length - 1])) {
            throw new IllegalArgumentException("Error: выражение не может кончаться значением или переменной");
        }
        for (int i = offset + 2; i < tokens.length - 1; i++) {
            if ((isNumber(tokens[i]) || isVar(tokens[i + 1]))
                    && isNumber(tokens[i + 1]) || isVar(tokens[i + 1])) {
                throw new IllegalArgumentException("Error: подряд два токена значений/переменных #" + i);
            }
            if(isOperation(tokens[i]) && isOperation(tokens[i + 1])){
                throw new IllegalArgumentException("Error: подряд два токена операций #" + i);
            }
        }
    }

    public static boolean isNumber(String token) {
        return token.matches("[0-9]+");
    }

    public static boolean isVar(String token) {
        return varsValues.containsKey(token);
    }

    public static boolean isOperation(String token) {
        return token.matches("[*/+-]");
    }

    public static void checkAllowToken(String token, int position) {
        boolean error = !isNumber(token) && !isOperation(token) && !isVar(token);
        if (error) {
            throw new IllegalArgumentException("Неожиданный токен " + token + " #" + position);
        }
    }

    public static void validateCalc(String[] tokens) {
        if (tokens.length < 3) {
            throw new IllegalArgumentException("Error: в команде вычисления недостаточно аргументов");
        }
        for (int i = 0; i < tokens.length; i++) {
            checkAllowToken(tokens[i], i);
        }
        checkPostfixSequence(tokens, 0);
    }


    enum CommandType {
        PRINT_VARIABLE,ASSIGN, CALCULATE
    }

}
