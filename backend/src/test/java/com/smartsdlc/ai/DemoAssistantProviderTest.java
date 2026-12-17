package com.smartsdlc.ai;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.smartsdlc.model.TaskType;
import org.junit.jupiter.api.Test;

class DemoAssistantProviderTest {
    private final DemoAssistantProvider provider = new DemoAssistantProvider();

    @Test
    void generatesBubbleSortForJava() {
        String result = provider.answer(TaskType.GENERATE, "Java", "Write Bubble Sort", "", "");
        assertTrue(result.contains("public class BubbleSort"));
        assertTrue(result.contains("bubbleSort"));
    }

    @Test
    void debugReportsMismatchedBraces() {
        String result = provider.answer(TaskType.DEBUG, "Java", "", "public class Demo {", "");
        assertTrue(result.toLowerCase().contains("brace mismatch"));
    }

    @Test
    void createsJUnitTemplateForJava() {
        String result = provider.answer(TaskType.TESTS, "Java", "", "class Demo {}", "");
        assertTrue(result.contains("org.junit.jupiter.api.Test"));
    }
}
