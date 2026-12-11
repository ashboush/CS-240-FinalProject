# Individual Reflection

For this project, I worked on designing and implementing AShM, a small custom assembly language. My contributions included defining the instruction set and architecture, implementing the Java simulator, creating example programs, and testing both valid and invalid programs. The final system supports arithmetic, logic, memory operations, comparisons, conditional and unconditional jumps, output, labels, and program termination.

One of the main things I learned was how individual assembly instructions affect the state of a simulated processor. Before this project, instructions such as LOAD, STORE, CMP, and conditional jumps could be viewed separately. Building AShM showed how registers, memory, the program counter, and flags work together during execution. I also learned why an assembler needs careful validation and why labels are easier to support with multiple parsing passes. The first pass can determine label locations, while the second pass can validate and prepare the instructions for execution.

Testing was another important part of the project. The automated tests helped verify individual instructions as well as error handling. Invalid-input tests were especially useful because a working language implementation must reject malformed programs instead of silently producing incorrect behavior.

One future improvement I would make is an interactive debugger. It could execute one instruction at a time and display the current PC, registers, zero flag, and selected memory locations after each step. This would make AShM more useful as an educational tool because users could directly observe how every instruction changes the simulated machine state.
