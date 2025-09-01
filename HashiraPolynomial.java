import java.io.*;
import java.math.BigInteger;
import java.util.*;
import org.json.JSONObject;

public class HashiraPolynomial {
    
    public static void main(String[] args) {
        // Test Case 1
        String testCase1 = """
            {
                "keys": {
                    "n": 4,
                    "k": 3
                },
                "1": {
                    "base": "10",
                    "value": "4"
                },
                "2": {
                    "base": "2",
                    "value": "111"
                },
                "3": {
                    "base": "10",
                    "value": "12"
                },
                "6": {
                    "base": "4",
                    "value": "213"
                }
            }
        """;
        
        // Test Case 2
        String testCase2 = """
            {
                "keys": {
                    "n": 10,
                    "k": 7
                },
                "1": {
                    "base": "6",
                    "value": "13444211440455345511"
                },
                "2": {
                    "base": "15",
                    "value": "aed7015a346d635"
                },
                "3": {
                    "base": "15",
                    "value": "6aeeb69631c227c"
                },
                "4": {
                    "base": "16",
                    "value": "e1b5e05623d881f"
                },
                "5": {
                    "base": "8",
                    "value": "316034514573652620673"
                },
                "6": {
                    "base": "3",
                    "value": "2122212201122002221120200210011020220200"
                },
                "7": {
                    "base": "3",
                    "value": "20120221122211000100210021102001201112121"
                },
                "8": {
                    "base": "6",
                    "value": "20220554335330240002224253"
                },
                "9": {
                    "base": "12",
                    "value": "45153788322a1255483"
                },
                "10": {
                    "base": "7",
                    "value": "1101613130313526312514143"
                }
            }
        """;
        
        System.out.println("Test Case 1 - Constant term: " + solve(testCase1));
        System.out.println("Test Case 2 - Constant term: " + solve(testCase2));
    }
    
    public static BigInteger solve(String jsonInput) {
        JSONObject json = new JSONObject(jsonInput);
        JSONObject keys = json.getJSONObject("keys");
        int n = keys.getInt("n");
        int k = keys.getInt("k");
        
        List<Point> points = new ArrayList<>();
        
        for (int i = 1; i <= n; i++) {
            if (json.has(String.valueOf(i))) {
                JSONObject root = json.getJSONObject(String.valueOf(i));
                int base = Integer.parseInt(root.getString("base"));
                String value = root.getString("value");
                
                BigInteger y = convertFromBase(value, base);
                points.add(new Point(BigInteger.valueOf(i), y));
            }
        }
        
        List<Point> selectedPoints = points.subList(0, k);
       
        return lagrangeConstantTerm(selectedPoints);
    }
    
    public static BigInteger convertFromBase(String value, int base) {
        BigInteger result = BigInteger.ZERO;
        BigInteger baseBig = BigInteger.valueOf(base);
        
        for (char c : value.toCharArray()) {
            int digit;
            if (Character.isDigit(c)) {
                digit = c - '0';
            } else {
                // Handle hexadecimal digits a-f
                digit = Character.toLowerCase(c) - 'a' + 10;
            }
            result = result.multiply(baseBig).add(BigInteger.valueOf(digit));
        }
        
        return result;
    }
    
    public static BigInteger lagrangeConstantTerm(List<Point> points) {
        BigInteger result = BigInteger.ZERO;
        
        for (int i = 0; i < points.size(); i++) {
            Point pi = points.get(i);
            BigInteger term = pi.y;
            
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;
            
            for (int j = 0; j < points.size(); j++) {
                if (i != j) {
                    Point pj = points.get(j);
                    // For x=0: numerator *= (0 - xj) = -xj
                    numerator = numerator.multiply(pj.x.negate());
                    // denominator *= (xi - xj)
                    denominator = denominator.multiply(pi.x.subtract(pj.x));
                }
            }
            
        
            term = term.multiply(numerator).divide(denominator);
            result = result.add(term);
        }
        
        return result;
    }
    
    static class Point {
        BigInteger x, y;
        
        Point(BigInteger x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
    }
}
