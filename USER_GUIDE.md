# AShM User Guide

## What is AShM?
AShM is a small custom assembly language designed to demonstrate how a CPU-style instruction set works. The Java simulator provides eight registers, 256 memory locations, a program counter, a zero flag, arithmetic and logic operations, memory access, control flow, and console output.

## Writing an AShM Program
AShM source files use the `.ashm` extension. Write one instruction per line. Registers are named R0 through R7. Operands are separated by commas.

Example:

    LOADI R1, 10
    LOADI R2, 5
    ADD R3, R1, R2
    PRINT R3
    HALT

Comments begin with `#`.

## Labels and Loops
A label ends with a colon and can be used by JMP, JZ, and JNZ.

    LOADI R1, 3
    LOADI R2, 1
    loop:
    PRINT R1
    SUB R1, R1, R2
    JNZ loop
    HALT

## Building
Install Java 11 or newer. Open a terminal in the project directory and run:

    javac AShM.java AShMTests.java

## Running
Run a source file with:

    java AShM examples/factorial.ashm

## Testing
Run the automated suite with:

    java AShMTests

## Errors
AShM reports line-numbered errors for invalid registers, unknown instructions, incorrect operand counts, undefined labels, invalid memory addresses, and immediate values outside the supported range.
