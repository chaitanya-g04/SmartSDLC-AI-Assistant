package com.smartsdlc.ai;

import com.smartsdlc.model.TaskType;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.ai.mode", havingValue = "demo", matchIfMissing = true)
public class DemoAssistantProvider implements AssistantProvider {

    @Override
    public String name() {
        return "demo";
    }

    @Override
    public String answer(TaskType taskType, String language, String prompt, String code, String conversationContext) {
        String lang = language == null || language.isBlank() ? "Java" : language;
        String safePrompt = prompt == null ? "" : prompt.trim();
        String safeCode = code == null ? "" : code.trim();

        return switch (taskType) {
            case GENERATE -> generateExample(lang, safePrompt);
            case DEBUG -> debugExample(lang, safeCode);
            case CORRECT -> correctExample(lang, safeCode);
            case EXPLAIN -> explainExample(lang, safeCode);
            case TESTS -> testsExample(lang, safeCode);
            case COMPLEXITY -> complexityExample(lang, safeCode);
        };
    }

    private String generateExample(String language, String prompt) {
        if (prompt.toLowerCase().contains("bubble") && language.equalsIgnoreCase("java")) {
            return "DEMO MODE — sample generation (not a live LLM response).\n\n"
                    + "```java\n"
                    + "import java.util.Arrays;\n\n"
                    + "public class BubbleSort {\n"
                    + "    public static void bubbleSort(int[] values) {\n"
                    + "        for (int i = 0; i < values.length - 1; i++) {\n"
                    + "            boolean swapped = false;\n"
                    + "            for (int j = 0; j < values.length - 1 - i; j++) {\n"
                    + "                if (values[j] > values[j + 1]) {\n"
                    + "                    int temp = values[j];\n"
                    + "                    values[j] = values[j + 1];\n"
                    + "                    values[j + 1] = temp;\n"
                    + "                    swapped = true;\n"
                    + "                }\n"
                    + "            }\n"
                    + "            if (!swapped) break;\n"
                    + "        }\n"
                    + "    }\n\n"
                    + "    public static void main(String[] args) {\n"
                    + "        int[] numbers = {5, 1, 4, 2, 8};\n"
                    + "        bubbleSort(numbers);\n"
                    + "        System.out.println(Arrays.toString(numbers));\n"
                    + "    }\n"
                    + "}\n```\n\n"
                    + "For production-quality generation and arbitrary requirements, configure a real AI endpoint.";
        }
        if (language.equalsIgnoreCase("python") && prompt.toLowerCase().contains("bubble")) {
            return "DEMO MODE — sample generation (not a live LLM response).\n\n"
                    + "```python\n"
                    + "def bubble_sort(values):\n"
                    + "    result = values.copy()\n"
                    + "    for i in range(len(result) - 1):\n"
                    + "        swapped = False\n"
                    + "        for j in range(len(result) - 1 - i):\n"
                    + "            if result[j] > result[j + 1]:\n"
                    + "                result[j], result[j + 1] = result[j + 1], result[j]\n"
                    + "                swapped = True\n"
                    + "        if not swapped:\n"
                    + "            break\n"
                    + "    return result\n\n"
                    + "print(bubble_sort([5, 1, 4, 2, 8]))\n`````".replace("`````", "```");
        }
        return "DEMO MODE is active. I received your " + language + " request: \"" + prompt + "\".\n\n"
                + "This offline demonstration includes a Bubble Sort sample for Java and Python. "
                + "To generate arbitrary programs, configure a real OpenAI-compatible AI endpoint in the backend environment variables.\n\n"
                + "Your request is saved in conversation history.";
    }

    private String debugExample(String language, String code) {
        if (code.isBlank()) return "Please paste the code you want me to inspect.";
        StringBuilder result = new StringBuilder("DEMO MODE — basic checks only; this is not a full compiler or AI analysis.\n\n");
        int openBraces = count(code, '{');
        int closeBraces = count(code, '}');
        int openParens = count(code, '(');
        int closeParens = count(code, ')');
        boolean issue = false;
        if (openBraces != closeBraces) {
            result.append("- Possible brace mismatch: { count = ").append(openBraces)
                    .append(", } count = ").append(closeBraces).append(".\n");
            issue = true;
        }
        if (openParens != closeParens) {
            result.append("- Possible parenthesis mismatch: ( count = ").append(openParens)
                    .append(", ) count = ").append(closeParens).append(".\n");
            issue = true;
        }
        if (language.equalsIgnoreCase("java") && code.contains("System.out.println(")
                && !code.matches("(?s).*System\\.out\\.println\\([^;]*\\);.*")) {
            result.append("- Check that each System.out.println(...) statement ends with a semicolon.\n");
            issue = true;
        }
        if (!issue) result.append("- No basic brace/parenthesis mismatch was detected by the demo checker. This does not prove the program compiles or is correct.\n");
        result.append("\nFor semantic bugs, type errors, edge cases, and reliable fixes, configure a real AI model or run the code in a separate test environment.");
        return result.toString();
    }

    private String correctExample(String language, String code) {
        if (code.isBlank()) return "Please paste the code you want corrected.";
        String corrected = code;
        if (language.equalsIgnoreCase("java")) {
            corrected = corrected.replaceAll("(?m)^(\\s*System\\.out\\.println\\([^;\\n]*\\))\\s*$", "$1;");
        }
        return "DEMO MODE — conservative example correction only. Review the result before use.\n\n"
                + "```" + language.toLowerCase() + "\n" + corrected + "\n```\n\n"
                + "The demo only applies a narrow Java println-semicolon heuristic. A real AI provider is needed for general code repair.";
    }

    private String explainExample(String language, String code) {
        if (code.isBlank()) return "Please paste code to explain.";
        return "DEMO MODE — I received your " + language + " code (" + code.split("\\R", -1).length
                + " lines).\n\nA full line-by-line explanation requires a real AI model. In the meantime, inspect the program from top to bottom: identify imports, class or function declarations, variables, control flow, method calls, and output statements.\n\n"
                + "```" + language.toLowerCase() + "\n" + code + "\n```";
    }

    private String testsExample(String language, String code) {
        if (code.isBlank()) return "Please paste the method or program for which you need test cases.";
        if (language.equalsIgnoreCase("java")) {
            return "DEMO MODE — starter JUnit 5 test template. Adapt the class and method names to your code.\n\n"
                    + "```java\n"
                    + "import org.junit.jupiter.api.Test;\n"
                    + "import static org.junit.jupiter.api.Assertions.*;\n\n"
                    + "class YourClassTest {\n"
                    + "    @Test\n"
                    + "    void testExpectedInput() {\n"
                    + "        // Arrange: create the input and expected value.\n"
                    + "        // Act: call the method under test.\n"
                    + "        // Assert: compare actual and expected values.\n"
                    + "        assertTrue(true); // Replace with a real assertion.\n"
                    + "    }\n"
                    + "}\n`````".replace("`````", "```")
                    + "\n\nInput received (for context): " + code.substring(0, Math.min(code.length(), 300));
        }
        return "DEMO MODE: create tests for normal input, empty input, boundary values, invalid input, and repeated calls.\n\n"
                + "A provider-backed response can generate tests tailored to the supplied " + language + " code.";
    }

    private String complexityExample(String language, String code) {
        if (code.isBlank()) return "Please paste code for complexity analysis.";
        String lower = code.toLowerCase();
        if (lower.contains("bubble") || (code.contains("for") && code.indexOf("for") != code.lastIndexOf("for"))) {
            return "DEMO MODE — rough heuristic: nested loops over the same input commonly indicate O(n²) time.\n\n"
                    + "If the algorithm repeatedly compares adjacent elements (such as Bubble Sort), its average and worst-case time complexity is O(n²), and its auxiliary space can be O(1) for an in-place implementation. Verify against the actual loops and allocations.";
        }
        return "DEMO MODE — a reliable complexity result depends on input size, loop bounds, recursion, data structures, and allocations. Inspect the code for loops and recursive calls. Configure a real AI endpoint for a tailored explanation.\n\nCode received in " + language + ".";
    }

    private int count(String value, char target) {
        int total = 0;
        for (int i = 0; i < value.length(); i++) if (value.charAt(i) == target) total++;
        return total;
    }
}
