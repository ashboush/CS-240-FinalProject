import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AShM - a small 16-bit educational assembly language simulator.
 *
 * Architecture:
 *   8 registers: R0-R7
 *   256 words of memory
 *   16-bit signed register/memory values
 *   Zero flag Z
 *   Program Counter PC
 *
 * Supported instructions:
 *   ADD, SUB, MUL, AND, OR, XOR, LOADI, LOAD, STORE,
 *   CMP, JMP, JZ, JNZ, PRINT, HALT
 */
public class AShM {
    private final short[] registers = new short[8];
    private final short[] memory = new short[256];
    private boolean zeroFlag = false;
    private int pc = 0;
    private boolean halted = false;
    private final List<String> output = new ArrayList<>();

    private static class Instruction {
        String opcode;
        String[] operands;
        int lineNumber;

        Instruction(String opcode, String[] operands, int lineNumber) {
            this.opcode = opcode;
            this.operands = operands;
            this.lineNumber = lineNumber;
        }
    }

    private final List<Instruction> program = new ArrayList<>();
    private final Map<String, Integer> labels = new HashMap<>();

    public void loadProgram(String source) {
        program.clear();
        labels.clear();
        resetMachine();

        String[] lines = source.split("\\R", -1);

        // Pass 1: remove comments, collect labels, and count instructions.
        int instructionIndex = 0;
        for (int i = 0; i < lines.length; i++) {
            String line = cleanLine(lines[i]);
            if (line.isEmpty()) {
                continue;
            }

            while (line.contains(":")) {
                int colon = line.indexOf(':');
                String label = line.substring(0, colon).trim();

                if (!label.matches("[A-Za-z_][A-Za-z0-9_]*")) {
                    throw error(i + 1, "Invalid label '" + label + "'.");
                }
                if (labels.containsKey(label)) {
                    throw error(i + 1, "Duplicate label '" + label + "'.");
                }

                labels.put(label, instructionIndex);
                line = line.substring(colon + 1).trim();

                if (line.isEmpty()) {
                    break;
                }
            }

            if (!line.isEmpty()) {
                instructionIndex++;
            }
        }

        // Pass 2: parse and validate instructions.
        for (int i = 0; i < lines.length; i++) {
            String line = cleanLine(lines[i]);
            if (line.isEmpty()) {
                continue;
            }

            while (line.contains(":")) {
                int colon = line.indexOf(':');
                line = line.substring(colon + 1).trim();
                if (line.isEmpty()) {
                    break;
                }
            }

            if (line.isEmpty()) {
                continue;
            }

            Instruction instruction = parseInstruction(line, i + 1);
            validateInstruction(instruction);
            program.add(instruction);
        }

        if (program.size() > 4096) {
            throw new IllegalArgumentException("Program is too large for 12-bit jump addresses.");
        }
    }

    public void run() {
        int steps = 0;
        final int maxSteps = 1_000_000;

        while (!halted) {
            if (pc < 0 || pc >= program.size()) {
                throw new IllegalStateException(
                    "Runtime error: PC moved outside the program before HALT."
                );
            }

            if (++steps > maxSteps) {
                throw new IllegalStateException(
                    "Runtime error: execution limit exceeded; possible infinite loop."
                );
            }

            execute(program.get(pc));
        }
    }

    private void execute(Instruction ins) {
        String op = ins.opcode;
        String[] a = ins.operands;

        switch (op) {
            case "ADD": {
                int rd = reg(a[0], ins.lineNumber);
                int rs = reg(a[1], ins.lineNumber);
                int rt = reg(a[2], ins.lineNumber);
                registers[rd] = (short) (registers[rs] + registers[rt]);
                setZero(registers[rd]);
                pc++;
                break;
            }
            case "SUB": {
                int rd = reg(a[0], ins.lineNumber);
                int rs = reg(a[1], ins.lineNumber);
                int rt = reg(a[2], ins.lineNumber);
                registers[rd] = (short) (registers[rs] - registers[rt]);
                setZero(registers[rd]);
                pc++;
                break;
            }
            case "MUL": {
                int rd = reg(a[0], ins.lineNumber);
                int rs = reg(a[1], ins.lineNumber);
                int rt = reg(a[2], ins.lineNumber);
                registers[rd] = (short) (registers[rs] * registers[rt]);
                setZero(registers[rd]);
                pc++;
                break;
            }
            case "AND": {
                int rd = reg(a[0], ins.lineNumber);
                int rs = reg(a[1], ins.lineNumber);
                int rt = reg(a[2], ins.lineNumber);
                registers[rd] = (short) (registers[rs] & registers[rt]);
                setZero(registers[rd]);
                pc++;
                break;
            }
            case "OR": {
                int rd = reg(a[0], ins.lineNumber);
                int rs = reg(a[1], ins.lineNumber);
                int rt = reg(a[2], ins.lineNumber);
                registers[rd] = (short) (registers[rs] | registers[rt]);
                setZero(registers[rd]);
                pc++;
                break;
            }
            case "XOR": {
                int rd = reg(a[0], ins.lineNumber);
                int rs = reg(a[1], ins.lineNumber);
                int rt = reg(a[2], ins.lineNumber);
                registers[rd] = (short) (registers[rs] ^ registers[rt]);
                setZero(registers[rd]);
                pc++;
                break;
            }
            case "LOADI": {
                int rd = reg(a[0], ins.lineNumber);
                registers[rd] = (short) Integer.parseInt(a[1]);
                setZero(registers[rd]);
                pc++;
                break;
            }
            case "LOAD": {
                int rd = reg(a[0], ins.lineNumber);
                int address = Integer.parseInt(a[1]);
                registers[rd] = memory[address];
                setZero(registers[rd]);
                pc++;
                break;
            }
            case "STORE": {
                int rs = reg(a[0], ins.lineNumber);
                int address = Integer.parseInt(a[1]);
                memory[address] = registers[rs];
                pc++;
                break;
            }
            case "CMP": {
                int rs = reg(a[0], ins.lineNumber);
                int rt = reg(a[1], ins.lineNumber);
                zeroFlag = registers[rs] == registers[rt];
                pc++;
                break;
            }
            case "JMP":
                pc = jumpTarget(a[0], ins.lineNumber);
                break;

            case "JZ":
                if (zeroFlag) {
                    pc = jumpTarget(a[0], ins.lineNumber);
                } else {
                    pc++;
                }
                break;

            case "JNZ":
                if (!zeroFlag) {
                    pc = jumpTarget(a[0], ins.lineNumber);
                } else {
                    pc++;
                }
                break;

            case "PRINT": {
                int rs = reg(a[0], ins.lineNumber);
                String value = Short.toString(registers[rs]);
                output.add(value);
                System.out.println(value);
                pc++;
                break;
            }
            case "HALT":
                halted = true;
                break;

            default:
                throw error(ins.lineNumber, "Unknown instruction '" + op + "'.");
        }
    }

    private Instruction parseInstruction(String line, int lineNumber) {
        String[] firstSplit = line.trim().split("\\s+", 2);
        String opcode = firstSplit[0].toUpperCase();
        String[] operands;

        if (firstSplit.length == 1 || firstSplit[1].trim().isEmpty()) {
            operands = new String[0];
        } else {
            String operandText = firstSplit[1].trim();
            String[] raw = operandText.split(",", -1);
            operands = new String[raw.length];
            for (int i = 0; i < raw.length; i++) {
                operands[i] = raw[i].trim();
                if (operands[i].isEmpty()) {
                    throw error(lineNumber, "Empty operand.");
                }
            }
        }

        return new Instruction(opcode, operands, lineNumber);
    }

    private void validateInstruction(Instruction ins) {
        switch (ins.opcode) {
            case "ADD":
            case "SUB":
            case "MUL":
            case "AND":
            case "OR":
            case "XOR":
                requireCount(ins, 3);
                validateRegister(ins.operands[0], ins.lineNumber);
                validateRegister(ins.operands[1], ins.lineNumber);
                validateRegister(ins.operands[2], ins.lineNumber);
                break;

            case "LOADI":
                requireCount(ins, 2);
                validateRegister(ins.operands[0], ins.lineNumber);
                int immediate = parseInteger(ins.operands[1], ins.lineNumber, "immediate");
                if (immediate < -256 || immediate > 255) {
                    throw error(ins.lineNumber,
                        "Immediate value out of range. LOADI supports -256 to 255.");
                }
                break;

            case "LOAD":
            case "STORE":
                requireCount(ins, 2);
                validateRegister(ins.operands[0], ins.lineNumber);
                int address = parseInteger(ins.operands[1], ins.lineNumber, "memory address");
                if (address < 0 || address > 255) {
                    throw error(ins.lineNumber,
                        "Memory address out of range. Valid addresses are 0-255.");
                }
                break;

            case "CMP":
                requireCount(ins, 2);
                validateRegister(ins.operands[0], ins.lineNumber);
                validateRegister(ins.operands[1], ins.lineNumber);
                break;

            case "JMP":
            case "JZ":
            case "JNZ":
                requireCount(ins, 1);
                validateJumpTarget(ins.operands[0], ins.lineNumber);
                break;

            case "PRINT":
                requireCount(ins, 1);
                validateRegister(ins.operands[0], ins.lineNumber);
                break;

            case "HALT":
                requireCount(ins, 0);
                break;

            default:
                throw error(ins.lineNumber,
                    "Unknown instruction '" + ins.opcode + "'.");
        }
    }

    private void requireCount(Instruction ins, int expected) {
        if (ins.operands.length != expected) {
            throw error(ins.lineNumber,
                ins.opcode + " expects " + expected + " operand"
                + (expected == 1 ? "" : "s")
                + ", but received " + ins.operands.length + ".");
        }
    }

    private void validateRegister(String token, int lineNumber) {
        if (!token.matches("R[0-7]")) {
            throw error(lineNumber,
                "Invalid register '" + token + "'. Valid registers are R0-R7.");
        }
    }

    private int reg(String token, int lineNumber) {
        validateRegister(token, lineNumber);
        return token.charAt(1) - '0';
    }

    private int parseInteger(String token, int lineNumber, String description) {
        try {
            return Integer.parseInt(token);
        } catch (NumberFormatException e) {
            throw error(lineNumber,
                "Invalid " + description + " '" + token + "'.");
        }
    }

    private void validateJumpTarget(String target, int lineNumber) {
        if (labels.containsKey(target)) {
            return;
        }

        try {
            int address = Integer.parseInt(target);
            if (address < 0 || address > 4095) {
                throw error(lineNumber,
                    "Jump address out of range. Valid addresses are 0-4095.");
            }
        } catch (NumberFormatException e) {
            throw error(lineNumber, "Undefined label '" + target + "'.");
        }
    }

    private int jumpTarget(String target, int lineNumber) {
        if (labels.containsKey(target)) {
            return labels.get(target);
        }
        return parseInteger(target, lineNumber, "jump address");
    }

    private void setZero(short value) {
        zeroFlag = value == 0;
    }

    private String cleanLine(String line) {
        int comment = line.indexOf('#');
        if (comment >= 0) {
            line = line.substring(0, comment);
        }
        return line.trim();
    }

    private IllegalArgumentException error(int lineNumber, String message) {
        return new IllegalArgumentException(
            "Line " + lineNumber + ": " + message
        );
    }

    private void resetMachine() {
        for (int i = 0; i < registers.length; i++) {
            registers[i] = 0;
        }
        for (int i = 0; i < memory.length; i++) {
            memory[i] = 0;
        }
        zeroFlag = false;
        pc = 0;
        halted = false;
        output.clear();
    }

    // Getters used by automated tests.
    public int getRegister(int index) {
        return registers[index];
    }

    public int getMemory(int address) {
        return memory[address];
    }

    public boolean getZeroFlag() {
        return zeroFlag;
    }

    public List<String> getOutput() {
        return new ArrayList<>(output);
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Usage: java AShM <program.ashm>");
            System.exit(1);
        }

        try {
            String source = Files.readString(Path.of(args[0]));
            AShM simulator = new AShM();
            simulator.loadProgram(source);
            simulator.run();
        } catch (IOException e) {
            System.err.println("Could not read file: " + args[0]);
            System.exit(1);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }
}
