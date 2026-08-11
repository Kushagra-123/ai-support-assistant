package com.kushagra.ai_support_assistant.tools;

import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Safe, deterministic arithmetic functions exposed to the LLM as tools. */

@Component
public class CalculatorTool {

    @Tool("Add two numbers")
    public BigDecimal add(@P("first number") BigDecimal first, @P("second number") BigDecimal second){
        return first.add(second);
    }

    @Tool("Subtract the second number from the first number")
    public BigDecimal subtract(@P("number to subtract from") BigDecimal first, @P("number to subtract") BigDecimal second){
        return first.subtract(second);
    }

    @Tool("Multiply two numbers")
    public BigDecimal multiply(@P("first number") BigDecimal first, @P("second number") BigDecimal second) { return first.multiply(second); }

    @Tool("Divide the first number by the second number")
    public BigDecimal divide(@P("number to divide") BigDecimal dividend, @P("number to divide by") BigDecimal divisor) {
        if (BigDecimal.ZERO.compareTo(divisor) == 0) {
            throw new IllegalArgumentException("A number cannot be divided by zero");
        }
        return dividend.divide(divisor, 10, RoundingMode.HALF_UP).stripTrailingZeros();
    }
}
