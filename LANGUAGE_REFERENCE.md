# AShM Language Reference

## Architecture
- Word size: 16 bits
- Registers: R0-R7
- Memory: 256 16-bit words, addresses 0-255
- Program Counter: PC selects the current instruction
- Flag: Z (zero flag)
- Execution: instructions execute sequentially until HALT unless a jump changes PC
- Arithmetic: 16-bit two's-complement wraparound

## Syntax
Instructions are case-insensitive in the parser. Registers are written R0-R7. Operands are comma-separated. Comments begin with `#`. Labels use `name:`.

## Encoding Conventions
DDD = destination register, SSS/TTT = source registers, A = address bits, I = immediate bits. Unused bits are zero.

| Instruction | Syntax | Semantics | Flag/Side Effect | 16-bit Encoding |
|---|---|---|---|---|
| ADD | `ADD Rd, Rs, Rt` | Rd = Rs + Rt | Updates Z | `0000 DDD SSS TTT 000` |
| SUB | `SUB Rd, Rs, Rt` | Rd = Rs - Rt | Updates Z | `0001 DDD SSS TTT 000` |
| MUL | `MUL Rd, Rs, Rt` | Rd = Rs * Rt | Updates Z | `0010 DDD SSS TTT 000` |
| AND | `AND Rd, Rs, Rt` | Bitwise AND | Updates Z | `0011 DDD SSS TTT 000` |
| OR | `OR Rd, Rs, Rt` | Bitwise OR | Updates Z | `0100 DDD SSS TTT 000` |
| XOR | `XOR Rd, Rs, Rt` | Bitwise XOR | Updates Z | `0101 DDD SSS TTT 000` |
| LOADI | `LOADI Rd, imm` | Rd = immediate | Updates Z | `0110 DDD IIIIIIIII` |
| LOAD | `LOAD Rd, addr` | Rd = Memory[addr] | Updates Z | `0111 DDD 0 AAAAAAAA` |
| STORE | `STORE Rs, addr` | Memory[addr] = Rs | Changes memory | `1000 SSS 0 AAAAAAAA` |
| CMP | `CMP Rs, Rt` | Compare Rs and Rt | Z=1 if equal, else 0 | `1001 SSS TTT 000000` |
| JMP | `JMP addr/label` | PC = target | Changes PC | `1010 AAAAAAAAAAAA` |
| JZ | `JZ addr/label` | Jump when Z=1 | May change PC | `1011 AAAAAAAAAAAA` |
| JNZ | `JNZ addr/label` | Jump when Z=0 | May change PC | `1100 AAAAAAAAAAAA` |
| PRINT | `PRINT Rs` | Print signed value in Rs | Console output | `1101 SSS 000000000` |
| HALT | `HALT` | Stop execution | Terminates program | `1110 000000000000` |

Opcode `1111` is reserved.

## Operand Ranges
- Registers: R0-R7
- Memory addresses: 0-255
- LOADI immediate: -256 through 255
- Numeric jump field: 0-4095

## Zero Flag
ADD, SUB, MUL, AND, OR, XOR, LOADI, and LOAD set Z to 1 when their resulting value is zero and 0 otherwise. CMP sets Z according to equality. STORE, jumps, PRINT, and HALT do not modify Z.
