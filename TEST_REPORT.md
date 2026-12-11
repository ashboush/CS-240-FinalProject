# AShM Final Test Report

## Test Environment
The final project was compiled and executed with Java using `javac AShM.java AShMTests.java` and `java AShMTests`.

## Result
All automated checks pass.

    Tests passed: 19
    Tests failed: 0

The complete console recording is stored in `results/test_results.txt`.

## Coverage
| Area | Verification | Result |
|---|---|---|
| ADD | 10 + 5 produces 15 | PASS |
| SUB | Equal operands produce zero | PASS |
| Zero flag | Zero arithmetic result sets Z | PASS |
| MUL | 6 * 4 produces 24 | PASS |
| AND | Bitwise AND result | PASS |
| OR | Bitwise OR result | PASS |
| XOR | Bitwise XOR result | PASS |
| STORE | Register value written to memory | PASS |
| LOAD | Stored value loaded into register | PASS |
| CMP/JZ | Equal comparison takes branch | PASS |
| JNZ | Loop continues until zero | PASS |
| JMP | Unconditional jump skips code | PASS |
| PRINT | Output is recorded correctly | PASS |
| Invalid register | R8 rejected | PASS |
| Unknown opcode | Invalid instruction rejected | PASS |
| Operand count | Missing operand rejected | PASS |
| Undefined label | Invalid jump label rejected | PASS |
| Memory bounds | Address 300 rejected | PASS |
| Immediate bounds | Immediate 300 rejected | PASS |

## Demonstration Program Verification
`examples/factorial.ashm` was executed and produced `120`.

`examples/memory_compare.ashm` was executed and produced `1`, indicating that the two values stored and reloaded from memory compared equal.

The three original Module 1 examples were also rerun and their outputs are included in the `results` directory.
