package com.example.urlshortener;

import com.example.urlshortener.service.CodeGenerator;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CodeGeneratorTest {

    @Test
    void generatesCorrectLength() {
        CodeGenerator gen = new CodeGenerator(8);
        String code = gen.generate();
        assertEquals(8, code.length());
    }

    @Test
    void generatesDifferentCodes() {
        CodeGenerator gen = new CodeGenerator(8);
        String a = gen.generate();
        String b = gen.generate();
        assertNotEquals(a, b);
    }
}
