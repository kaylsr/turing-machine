# Command Based Turing Tape Simulator

Automata Theory and Formal Languages (CSCC15) | Author: Kayla Roa

A command-line simulator that reads a small assembly-like program and runs it on a Turing-style tape. The interpreter is written from scratch in Java, with no outside Turing machine engine and no code generation.

## Language and version
Java 14 or newer. Tested on OpenJDK 25.0.4 (Temurin).

## Offline dependencies
None. Only the standard Java library is used.

## Setup and run
All `.java` files are in the `src/` folder. Run these commands from the project root folder.

Compile:

```bash
javac -d bin src/*.java
```

Run with prompts:
```bash
java -cp bin Main
```

Or run with arguments:
```bash
java -cp bin Main <program_file> <input_tape> [step_limit]
```

Examples:
```bash
java -cp bin Main samples/append_one.txt 101       # input 101, default limit 10000
java -cp bin Main samples/append_one.txt "" 5      # empty input, step limit 5
```

If the folder path has spaces, put it in quotes.

## Controls
After the program loads, type one of these (upper or lower case):

| Command | Action |
|---------|--------|
| `step` | Run one instruction and show the configuration |
| `run` | Run until HALT, an error, or the step limit, then show the configuration |
| `reset` | Restore the original input, head 0, first instruction, steps 0 |
| `quit` | Exit |

After HALTED, ERROR, or LIMIT REACHED, you must `reset` before `step` or `run` works again.

## File and input formats

**Program file** (plain text):
- One instruction per line, with an optional label before it: `scan: RIGHT`
- Commands: `LEFT`, `RIGHT`, `WRITE s`, `IF s GOTO label`, `GOTO label`, `HALT` (uppercase only)
- Labels are case-sensitive, match `[A-Za-z][A-Za-z0-9_]*`, and must be unique. Every jump target must exist.
- A symbol is exactly one non-whitespace character, with no quotes.
- Tokens are separated by spaces or tabs. Blank lines are ignored.
- Comments are not supported. A label-only line is invalid.
- The whole program is checked before running. A mistake shows the line number and a reason, and the machine does not start.

**Input Tape:**
- Text with no spaces or tabs. The first character goes at position 0.
- `_` is a blank. Every untouched cell is `_`.
- For an empty input, press Enter at the `Input Tape:` prompt, or type `""` on the command line.
- Symbols are case-sensitive.

**Step Limit:**
- A positive whole number. The default is 10000.
- It counts all steps since the last reset.
- LIMIT REACHED only means the run was cut off. It does not prove the program never halts.

**Display:** the tape window with indices and a `^` head marker, the head index, the next instruction, the step count, and the status. The window shows every non-blank cell and the head.

## Known limitations
- Command-line only (no graphical interface).
- The step limit must fit in a Java `int`.
- To change the program, input, or step limit, restart the simulator. `reset` keeps them the same.
- `run` shows only the final configuration, not each step.
- A very wide display appears if the head moves far to the right.
- A label must be followed by a space before the instruction (`scan: RIGHT`, not `scan:RIGHT`).

## Other files in the submission

- Sample Program Files: `samples/` 
- Test Record: `TEST_RECORDS.md`
- Design Explanation w AI-Assist Disclosures: `DESIGN.md`
- Automated tests: `src/TestRunner.java`. (After compiling, run from the project root: java -cp bin TestRunner samples)
