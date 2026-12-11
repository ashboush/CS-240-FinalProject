import java.util.Arrays;
import java.util.List;

public class AShMTests {
    private static int passed = 0;
    private static int failed = 0;

    private static AShM run(String source) {
        AShM machine = new AShM();
        machine.loadProgram(source);
        machine.run();
        return machine;
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS: " + name);
        } else {
            failed++;
            System.out.println("FAIL: " + name);
        }
    }

    private static void expectError(String name, String source, String expectedText) {
        try {
            AShM machine = new AShM();
            machine.loadProgram(source);
            machine.run();
            failed++;
            System.out.println("FAIL: " + name + " (no error produced)");
        } catch (IllegalArgumentException | IllegalStateException e) {
            if (e.getMessage().contains(expectedText)) {
                passed++;
                System.out.println("PASS: " + name);
            } else {
                failed++;
                System.out.println("FAIL: " + name + " (" + e.getMessage() + ")");
            }
        }
    }

    public static void main(String[] args) {
        // 1. ADD
        AShM add = run(
            "LOADI R1, 10\n" +
            "LOADI R2, 5\n" +
            "ADD R3, R1, R2\n" +
            "HALT\n"
        );
        check("ADD computes 10 + 5", add.getRegister(3) == 15);

        // 2. SUB and zero flag
        AShM sub = run(
            "LOADI R1, 7\n" +
            "LOADI R2, 7\n" +
            "SUB R3, R1, R2\n" +
            "HALT\n"
        );
        check("SUB produces zero", sub.getRegister(3) == 0);
        check("SUB sets zero flag", sub.getZeroFlag());

        // 3. MUL
        AShM mul = run(
            "LOADI R1, 6\n" +
            "LOADI R2, 4\n" +
            "MUL R3, R1, R2\n" +
            "HALT\n"
        );
        check("MUL computes 6 * 4", mul.getRegister(3) == 24);

        // 4. AND
        AShM and = run(
            "LOADI R1, 6\n" +
            "LOADI R2, 3\n" +
            "AND R3, R1, R2\n" +
            "HALT\n"
        );
        check("AND computes bitwise AND", and.getRegister(3) == 2);

        // 5. OR
        AShM or = run(
            "LOADI R1, 4\n" +
            "LOADI R2, 1\n" +
            "OR R3, R1, R2\n" +
            "HALT\n"
        );
        check("OR computes bitwise OR", or.getRegister(3) == 5);

        // 6. XOR
        AShM xor = run(
            "LOADI R1, 7\n" +
            "LOADI R2, 3\n" +
            "XOR R3, R1, R2\n" +
            "HALT\n"
        );
        check("XOR computes bitwise XOR", xor.getRegister(3) == 4);

        // 7. STORE and LOAD
        AShM memory = run(
            "LOADI R1, 25\n" +
            "STORE R1, 100\n" +
            "LOAD R2, 100\n" +
            "HALT\n"
        );
        check("STORE changes memory", memory.getMemory(100) == 25);
        check("LOAD retrieves memory", memory.getRegister(2) == 25);

        // 8. CMP and JZ
        AShM jz = run(
            "LOADI R1, 8\n" +
            "LOADI R2, 8\n" +
            "CMP R1, R2\n" +
            "JZ equal\n" +
            "LOADI R3, 1\n" +
            "HALT\n" +
            "equal:\n" +
            "LOADI R3, 9\n" +
            "HALT\n"
        );
        check("CMP/JZ takes equal branch", jz.getRegister(3) == 9);

        // 9. JNZ loop
        AShM loop = run(
            "LOADI R1, 3\n" +
            "LOADI R2, 1\n" +
            "loop:\n" +
            "SUB R1, R1, R2\n" +
            "JNZ loop\n" +
            "HALT\n"
        );
        check("JNZ loop reaches zero", loop.getRegister(1) == 0);

        // 10. JMP
        AShM jump = run(
            "JMP target\n" +
            "LOADI R1, 1\n" +
            "target:\n" +
            "LOADI R1, 7\n" +
            "HALT\n"
        );
        check("JMP skips instructions", jump.getRegister(1) == 7);

        // 11. PRINT
        AShM print = run(
            "LOADI R1, 42\n" +
            "PRINT R1\n" +
            "HALT\n"
        );
        check("PRINT records output",
            print.getOutput().equals(Arrays.asList("42")));

        // Invalid input tests.
        expectError(
            "Invalid register rejected",
            "ADD R8, R1, R2\nHALT\n",
            "Invalid register"
        );

        expectError(
            "Unknown instruction rejected",
            "BANANA R1, R2\nHALT\n",
            "Unknown instruction"
        );

        expectError(
            "Wrong operand count rejected",
            "ADD R1, R2\nHALT\n",
            "expects 3 operands"
        );

        expectError(
            "Undefined label rejected",
            "JMP nowhere\nHALT\n",
            "Undefined label"
        );

        expectError(
            "Bad memory address rejected",
            "LOAD R1, 300\nHALT\n",
            "Memory address out of range"
        );

        expectError(
            "Immediate overflow rejected",
            "LOADI R1, 300\nHALT\n",
            "Immediate value out of range"
        );

        System.out.println();
        System.out.println("Tests passed: " + passed);
        System.out.println("Tests failed: " + failed);

        if (failed > 0) {
            System.exit(1);
        }
    }
}
