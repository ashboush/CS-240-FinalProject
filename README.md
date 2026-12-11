# AShM - Custom 16-bit Assembly Language Simulator

AShM is a small educational assembly language implemented as a custom Java interpreter/simulator. It models a simple CPU with eight registers, 256 words of memory, a program counter, and a zero flag.

## Features

- 16-bit signed values
- 8 registers: `R0` through `R7`
- 256 memory locations: `0` through `255`
- Labels and conditional/unconditional jumps
- Zero flag for arithmetic, logic, loads, and comparisons
- 15 instructions: `ADD`, `SUB`, `MUL`, `AND`, `OR`, `XOR`, `LOADI`, `LOAD`, `STORE`, `CMP`, `JMP`, `JZ`, `JNZ`, `PRINT`, `HALT`
- Line-numbered errors for invalid source programs
- Automated normal, control-flow, memory, and invalid-input tests

## Requirements

Java 11 or newer.

Check Java:

```bash
java -version
javac -version
```

## Build

From the repository folder:

```bash
javac AShM.java AShMTests.java
```

## Run a Program

```bash
java AShM examples/factorial.ashm
```

Expected output:

```text
120
```

Second nontrivial demo:

```bash
java AShM examples/memory_compare.ashm
```

Expected output:

```text
1
```

## Run the Tests

```bash
java AShMTests
```

The current verified result is:

```text
Tests passed: 19
Tests failed: 0
```

The full recorded run is in `results/test_results.txt`.

## Language Syntax

Comments begin with `#` and labels end in `:`.

```asm
LOADI R1, 5
LOADI R2, 1
loop:
MUL R2, R2, R1
SUB R1, R1, R2
JNZ loop
HALT
```

For a correct factorial example, see `examples/factorial.ashm`.

## Project Structure

```text
AShM.java                 Main interpreter/simulator
AShMTests.java            Automated tests
LANGUAGE_REFERENCE.md     Instruction and architecture reference
TEST_REPORT.md            Test coverage and results
examples/                 AShM source programs
results/                  Recorded outputs and test results
```

## Two Demonstration Programs

### 1. Factorial

`examples/factorial.ashm` computes `5!` with a loop. Expected and actual output: `120`.

### 2. Memory + Comparison + Branching

`examples/memory_compare.ashm` stores a value in memory, loads it back, compares the values, and branches to print `1` when they match. Expected and actual output: `1`.

## Limitations

- No interactive debugger or single-step execution.
- Only the zero flag is implemented.
- Memory is limited to 256 words.
- `PRINT` outputs signed integer register values only.
- The simulator executes parsed instructions directly; it does not emit a standalone binary executable.
