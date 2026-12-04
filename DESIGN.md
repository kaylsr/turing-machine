# Design Explanation

Command Based Turing Tape Simulator | Automata Theory and Formal Languages (CSCC15) | Author: Kayla Roa

## 1. Overview

The simulator has three jobs, and each job is in its own classes:

1. **Parsing:** turn the program text into a checked list of instructions (`Parser`, `Program`, `Instructions`, `Operations`, `ProgramException`).
2. **Machine state and execution:** hold the tape, head, program counter, step count, and status, and run one instruction at a time (`Machine`, `Tape`, `Status`).
3. **Interface:** read the user's choices and print the configuration (`Main`).

The parser never touches the tape. The machine never reads text. `Main` never changes machine state directly: it only calls `step()`, `run()`, and `reset()` and reads the getters. Because of this, a small change (a new command, a new rule) only touches a few places.

## 2. Machine state

A machine configuration is stored in `Machine`:

| Field | Meaning |
|-------|---------|
| `tape` | The tape contents (a `Tape` object). |
| `head` | The head position, an `int`. It starts at 0 and never goes below 0. |
| `pc` | The program counter: the index of the next instruction in the instruction list. |
| `steps` | How many instructions have been executed since the last reset. |
| `status` | `READY`, `HALTED`, `ERROR`, or `LIMIT_REACHED`. |
| `statusMessage` | The reason text for an error or the step limit. |

These fields never change after the machine is created: `program`, `originalInput`, and `stepLimit`.

**The tape.** `Tape` uses a `HashMap<Integer, Character>` that stores only non-blank cells.
- Reading a position that is not in the map gives `_`, so untouched cells are blank, and the tape has no right-hand limit.
- Writing `_` removes the cell from the map. This is how `WRITE _` erases a cell, and it never shifts other cells.
- `displayEndIndex(head)` gives the highest non-blank position or the head position, whichever is larger. `Main` uses it so the display never hides a non-blank cell.

**The program.** `Program` holds an unmodifiable list of `Instructions` and an unmodifiable map from each label to the index of the instruction after it. Labels are turned into instruction indexes, so a jump is just `pc = labels.get(target)`.

**Reset.** `reset()` builds a new empty tape, copies the original input onto it starting at position 0, and sets head 0, pc 0, steps 0, status `READY`, and an empty message. This is why Reset always returns to the original input.

## 3. Parsing and validation

`Parser.parse` goes through the file once, line by line, and checks the whole program before the machine is created. On the first problem, it throws a `ProgramException` with the source line number and a reason, so execution never starts.

For each non-blank line it:
1. Splits the line into tokens on spaces and tabs.
2. If the first token ends with `:`, treats it as a label. It checks the label is well formed and not a duplicate, then records `label -> instruction index`.
3. Rejects the line if nothing follows the label.
4. Looks up the command. Only exact uppercase names are accepted, so anything else (including `right` and `# comment`) is an unknown command.
5. Checks the argument count for that command and that each symbol is exactly one character.

After all lines are read, it rejects an empty program and checks that every `IF` or `GOTO` target is a defined label. Forward jumps work because this check happens at the end.

## 4. Execution

`Machine.step()` runs one instruction. The order of the work matters:

1. If the status is not `READY`, do nothing. The user must `reset` first.
2. If `pc` is outside the instruction list, set `ERROR` (a safety check).
3. Fetch the instruction at `pc` and add 1 to `steps`. Every executed instruction is one step, including `IF`, `GOTO`, and `HALT`.
4. Run the instruction:

| Command | Effect on tape / head / pc |
|---------|----------------------------|
| `LEFT` | `head--` only if `head > 0`; then `pc++`. At position 0 the head stays, and it still counts as a step. |
| `RIGHT` | `head++`; `pc++`. |
| `WRITE s` | `tape.write(head, s)`; `pc++`. The head does not move. |
| `IF s GOTO L` | If `tape.read(head) == s`, then `pc` = the index of `L`; otherwise `pc++`. |
| `GOTO L` | `pc` = the index of `L`. Tape and head do not change. |
| `HALT` | Status becomes `HALTED`. Tape, head, and pc do not change, so pc stays on `HALT`. |

5. **After-instruction checks, in this order:**
   - If the status is still `READY` and `pc` is past the last instruction, set `ERROR` ("fell past the final instruction"). Falling off the end is never a successful halt.
   - If the status is still `READY` and `steps >= stepLimit`, set `LIMIT_REACHED`.

Because the limit check only runs when the status is still `READY`, a `HALT` or an error on the last allowed step stays `HALTED` or `ERROR`. `LIMIT_REACHED` only means the run was cut off. It does not prove the program never halts.

`Machine.run()` simply calls `step()` while the status is `READY`. So Step and Run always give the same final configuration for the same program and input.

## 5. Interface

`Main` reads the program file, input tape, and step limit, either from prompts or from command-line arguments. It then calls `Parser.parse` and creates the `Machine`. A parse error or a bad input or limit is printed and the program stops before any execution.

After that, `Main` loops on the commands `step`, `run`, `reset`, and `quit`. If the status is not `READY`, `step` and `run` are refused with a message that tells the user to reset. `printConfiguration` prints the tape window with indices and a `^` under the head, the head index, the next instruction (with its label, if any), the step count, and the status.

## 6. AI-assistance disclosure

**Tool:** Claude (Anthropic), used through the chat interface during development (about Nov 26 - Dec 4, 2026).

**Purpose and affected components:**

| Purpose | Affected components |
|---------|---------------------|
| Explained the project requirements and helped plan the approach (which classes to make, how to split parsing from execution) | Overall design |
| Helped find and fix errors (compile errors, wrong output) | [e.g. `Main.java`, `Machine.java`, `Parser.java`] |
| Helped write and check test cases | `TestRunner.java`, `TEST_RECORDS.md`, `samples/` |
| Helped draft and format documents | `README.md`, `DESIGN.md` |
| Helped me review and study the code | All source files |
