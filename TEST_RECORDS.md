# Test Record - Command Based Turing Tape Simulator

## A. Execution tests

| ID | What it tests | Program file | Input | Step limit | Expected outcome | Actual outcome | Pass/Fail |
|----|---------------|--------------|-------|-----------|------------------|----------------|-----------|
| T01 | Example program; IF true and false; forward and backward jump; RIGHT, WRITE, GOTO, HALT; moving right beyond the input | append_one.txt | `101` | default | HALTED, 12 steps, cells 0-3 = `1011`, head = 3 | HALTED, 12 steps, 1011, head 3 | PASS |
| T02 | Example program with explicitly empty input; untouched cell read as blank | append_one.txt | (empty) | default | HALTED, 3 steps, cell 0 = `1`, head = 0 | HALTED, 3 steps, cell 0 = 1, head 0 | PASS |
| T03 | Immediate HALT; tape and head unchanged | halt_now.txt | `abc` | default | HALTED, 1 step, tape = `abc`, head = 0 | HALTED, 1 step, abc, head 0 | PASS |
| T04 | LEFT moves one cell left; WRITE replaces a symbol | left_move.txt | `xyz` | default | HALTED, 5 steps, tape = `xQz`, head = 1 | HALTED, 5 steps, xQz, head 1 | PASS |
| T05 | LEFT at position 0 does not move the head but counts as a step; WRITE replaces a symbol | left_boundary.txt | `a` | default | HALTED, 3 steps, tape = `Z`, head = 0 | HALTED, 3 steps, Z, head 0 | PASS |
| T06 | IF true (lowercase match); WRITE _ erases without shifting other cells | erase_and_case.txt | `aB` | default | HALTED, 4 steps, tape = `_B` (cell 0 blank, cell 1 = `B`), head = 1 | HALTED, 4 steps, _B, head 1 | PASS |
| T07 | Case-sensitive comparison: `A` is not `a`, so IF is false | erase_and_case.txt | `Ab` | default | HALTED, 2 steps, tape = `Ab`, head = 0 | HALTED, 2 steps, Ab, head 0 | PASS |
| T08 | Non-binary symbols | append_one.txt | `abc` | default | HALTED, 12 steps, tape = `abc1`, head = 3 | HALTED, 12 steps, abc1, head 3 | PASS |
| T09 | `_` inside the input is a blank, so the scan stops there | append_one.txt | `1_1` | default | HALTED, 6 steps, tape = `111`, head = 1 | HALTED, 6 steps, 111, head 1 | PASS |
| T10 | Looping program reaches the step limit | infinite_loop.txt | (empty) | 10 | LIMIT REACHED, 10 steps, head = 0 | LIMIT REACHED, 10 steps, head 0 | PASS |
| T11 | Falling past the final instruction is a runtime ERROR; tape, head and steps are kept | fall_off_end.txt | (empty) | default | ERROR, 2 steps, head = 1, cell 0 blank, cell 1 = `X` | ERROR, 2 steps, head 1, cell 0 blank, cell 1 = X | PASS |
| T12 | HALT exactly on the last permitted step | append_one.txt | (empty) | 3 | HALTED (not LIMIT REACHED), 3 steps, cell 0 = `1` | HALTED, 3 steps, cell 0 = 1 | PASS |
| T13 | One step short of T12 | append_one.txt | (empty) | 2 | LIMIT REACHED, 2 steps, cell 0 = `1` | LIMIT REACHED, 2 steps, cell 0 = 1 | PASS |

## B. Step, Run and Reset tests (manual)

| ID | What it tests | Program file | Input | How to test | Expected outcome | Actual outcome | Pass/Fail |
|----|---------------|--------------|-------|-------------|------------------|----------------|-----------|
| T14 | Step and Run give the same final configuration | append_one.txt | `101` | Load, press Step 12 times. Reset. Load again and press Run. | Both ways: HALTED, 12 steps, tape = `1011`, head = 3 | Step 12 times: HALTED, 12 steps, 1011, head 3. Run: HALTED, 12 steps, 1011, head 3. Both final states are identical. | PASS |
| T15 | Reset after execution | append_one.txt | `101` | Run to HALT, then Reset. | Tape = `101`, head = 0, next instruction = first instruction, steps = 0 | After Reset: 101, head 0, next scan: IF _ GOTO append, steps 0, Ready | PASS |
| T16 | Step after terminal status needs Reset | append_one.txt | `101` | Run to HALT, then Step. | Step is refused; configuration unchanged | Status is HALTED. Use 'reset' before stepping again. (nothing changed) | PASS |
| T17 | Run after terminal status needs Reset | append_one.txt | `101` | Run to HALT, then Run. | Run is refused; configuration unchanged | Status is HALTED. Use 'reset' before running again. (nothing changed) | PASS |
| T18 | Initial display and display after each Step | append_one.txt | `101` | Load and look at the display, then press Step once. | Shows tape window with indices, head marker, head index, next instruction, step count (0, then 1) | Display at start (steps 0), then after one Step (steps 1, next RIGHT) | PASS |

## C. Validation-error tests

Expected for every test: a validation error that shows the source line number and a useful reason. Execution must not start.

| ID | Error category | Program file | Expected line | Actual outcome | Pass/Fail |
|----|----------------|--------------|---------------|----------------|-----------|
| V01 | Empty program (only blank lines) | invalid_empty.txt | (whole program) | Parse error - Line 1: Program is empty. | Pass |
| V02 | Unknown command (`JUMP`) | invalid_unknown_command.txt | 2 | Parse error - Line 2: Unknown command 'JUMP'. | Pass |
| V03 | Wrong argument count (`WRITE` with no symbol) | invalid_arg_count.txt | 2 | Parse error - Line 2: WRITE expects 1 symbol argument, got 0. | Pass |
| V04 | Symbol is not exactly one character (`ab`) | invalid_symbol_length.txt | 1 | Parse error - Line 1: Symbol 'ab' must be a single character. | Pass |
| V05 | Malformed label (`1start` begins with a digit) | invalid_malformed_label.txt | 1 | Parse error - Line 1: Invalid label '1start'. | Pass |
| V06 | Duplicate label (`a` used twice) | invalid_duplicate_label.txt | 2 | Parse error - Line 2: Duplicate label 'a'. | Pass |
| V07 | Undefined jump target (`nowhere`) | invalid_undefined_label.txt | 1 | Parse error - Line 1: Undefined jump target 'nowhere'. | Pass |
| V08 | Label-only line | invalid_label_only.txt | 1 | Parse error - Line 1: Label without an instruction. | Pass |
| V09 | Lowercase command (`right`) | invalid_lowercase_command.txt | 1 | Parse error - Line 1: Unknown command 'right'. | Pass |
| V10 | Unsupported comment (`# comment`) | invalid_comment.txt | 1 | Parse error - Line 1: Unknown command '#'. | Pass |

## D. Input tape and step limit tests

Used `append_one.txt` for all of these.

| ID | What it tests | Input | Step limit | Expected outcome | Actual outcome | Pass/Fail |
|----|---------------|-------|-----------|------------------|----------------|-----------|
| I01 | Space inside the input | `10 1` | default | Input rejected; no execution | "Input tape contains whitespace", no execution | PASS |
| I02 | Tab inside the input | `10<TAB>1` | default | Input rejected; no execution | "Input tape contains whitespace", no execution | PASS |
| L01 | Step limit is zero | `101` | 0 | Limit rejected; no execution | Rejected, no execution | PASS |
| L02 | Step limit is negative | `101` | -3 | Limit rejected; no execution | Rejected, no execution | PASS |
| L03 | Step limit is not a number | `101` | abc | Limit rejected; no execution | Rejected, no execution | PASS |
| L04 | Step limit is not a whole number | `101` | 2.5 | Limit rejected; no execution | Rejected, no execution | PASS |
