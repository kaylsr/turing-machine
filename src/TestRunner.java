import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Automated tests for the Turing Tape Simulator.
 * Test IDs match TEST_RECORDS.md (T01-T18, V01-V10, I01-I02, L01-L04).
 *
 * Compile (inside src/):  javac *.java
 * Run (inside src/):      java TestRunner
 * Optional samples path:  java TestRunner path/to/samples
 */
public class TestRunner {
    private static final int DEFAULT_LIMIT = 10_000;
    private static String samples = "../samples";
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        if (args.length > 0) {
            samples = args[0];
        }

        System.out.println("=== A. Execution tests ===");
        sectionA();
        System.out.println("\n=== B. Step, Run and Reset tests ===");
        sectionB();
        System.out.println("\n=== C. Validation-error tests ===");
        sectionC();
        System.out.println("\n=== D. Input tape and step limit tests ===");
        sectionD();

        System.out.println("\nPassed: " + passed + "   Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ---------- Section A ----------

    private static void sectionA() {
        exec("T01", "append_one.txt", "101", DEFAULT_LIMIT, Status.HALTED, 12, "1011", 3);
        exec("T02", "append_one.txt", "", DEFAULT_LIMIT, Status.HALTED, 3, "1", 0);
        exec("T03", "halt_now.txt", "abc", DEFAULT_LIMIT, Status.HALTED, 1, "abc", 0);
        exec("T04", "left_move.txt", "xyz", DEFAULT_LIMIT, Status.HALTED, 5, "xQz", 1);
        exec("T05", "left_boundary.txt", "a", DEFAULT_LIMIT, Status.HALTED, 3, "Z", 0);
        exec("T06", "erase_and_case.txt", "aB", DEFAULT_LIMIT, Status.HALTED, 4, "_B", 1);
        exec("T07", "erase_and_case.txt", "Ab", DEFAULT_LIMIT, Status.HALTED, 2, "Ab", 0);
        exec("T08", "append_one.txt", "abc", DEFAULT_LIMIT, Status.HALTED, 12, "abc1", 3);
        exec("T09", "append_one.txt", "1_1", DEFAULT_LIMIT, Status.HALTED, 6, "111", 1);
        exec("T10", "infinite_loop.txt", "", 10, Status.LIMIT_REACHED, 10, "_", 0);
        exec("T11", "fall_off_end.txt", "", DEFAULT_LIMIT, Status.ERROR, 2, "_X", 1);
        exec("T12", "append_one.txt", "", 3, Status.HALTED, 3, "1", 0);
        exec("T13", "append_one.txt", "", 2, Status.LIMIT_REACHED, 2, "1", 0);
    }

    private static void exec(String id, String file, String input, int limit,
                             Status status, int steps, String tape, int head) {
        try {
            Machine m = new Machine(load(file), input, limit);
            m.run();
            boolean ok = m.getStatus() == status
                    && m.getSteps() == steps
                    && m.getHead() == head
                    && tapeText(m, tape.length()).equals(tape)
                    && m.getTape().highestNonBlank() < tape.length();
            report(id, ok, describe(m, tape.length()));
        } catch (Exception e) {
            report(id, false, "unexpected exception: " + e);
        }
    }

    // ---------- Section B ----------

    private static void sectionB() {
        try {
            // T14: Step 12 times gives the same result as Run
            Machine stepped = new Machine(load("append_one.txt"), "101", DEFAULT_LIMIT);
            for (int i = 0; i < 12; i++) {
                stepped.step();
            }
            Machine ran = new Machine(load("append_one.txt"), "101", DEFAULT_LIMIT);
            ran.run();
            boolean t14 = snapshot(stepped).equals(snapshot(ran))
                    && ran.getStatus() == Status.HALTED
                    && ran.getSteps() == 12
                    && tapeText(ran, 4).equals("1011")
                    && ran.getHead() == 3;
            report("T14", t14, "step x12: " + snapshot(stepped) + " | run: " + snapshot(ran));

            // T15: Reset after execution
            ran.reset();
            boolean t15 = tapeText(ran, 4).equals("101_")
                    && ran.getHead() == 0
                    && ran.getPc() == 0
                    && ran.getSteps() == 0
                    && ran.getStatus() == Status.READY;
            report("T15", t15, "after reset: " + snapshot(ran));

            // T16: Step after terminal status is refused, nothing changes
            Machine m16 = new Machine(load("append_one.txt"), "101", DEFAULT_LIMIT);
            m16.run();
            String before16 = snapshot(m16);
            boolean refused16 = !m16.step();
            report("T16", refused16 && before16.equals(snapshot(m16)),
                    "step returned " + !refused16 + "; state " + snapshot(m16));

            // T17: Run after terminal status is refused, nothing changes
            Machine m17 = new Machine(load("append_one.txt"), "101", DEFAULT_LIMIT);
            m17.run();
            String before17 = snapshot(m17);
            m17.run();
            report("T17", before17.equals(snapshot(m17)), "state " + snapshot(m17));

            // T18: initial display and display after one Step
            Machine m18 = new Machine(load("append_one.txt"), "101", DEFAULT_LIMIT);
            String first = capture(() -> Main.printConfiguration(m18));
            m18.step();
            String second = capture(() -> Main.printConfiguration(m18));
            boolean t18 = first.contains("Index")
                    && first.contains("^")
                    && first.contains("Head Index: 0")
                    && first.contains("Next Instruction: scan: IF _ GOTO append")
                    && first.contains("Steps: 0")
                    && second.contains("Steps: 1")
                    && second.contains("Next Instruction: RIGHT");
            report("T18", t18, "display has index row, ^ marker, head index, next instruction, steps 0 then 1");
        } catch (Exception e) {
            report("T14-T18", false, "unexpected exception: " + e);
        }
    }

    // ---------- Section C ----------

    private static void sectionC() {
        invalid("V01", "invalid_empty.txt", 1);
        invalid("V02", "invalid_unknown_command.txt", 2);
        invalid("V03", "invalid_arg_count.txt", 2);
        invalid("V04", "invalid_symbol_length.txt", 1);
        invalid("V05", "invalid_malformed_label.txt", 1);
        invalid("V06", "invalid_duplicate_label.txt", 2);
        invalid("V07", "invalid_undefined_label.txt", 1);
        invalid("V08", "invalid_label_only.txt", 1);
        invalid("V09", "invalid_lowercase_command.txt", 1);
        invalid("V10", "invalid_comment.txt", 1);
    }

    private static void invalid(String id, String file, int expectedLine) {
        try {
            load(file);
            report(id, false, "program was accepted (no error)");
        } catch (ProgramException e) {
            report(id, e.getLineNumber() == expectedLine, e.getMessage());
        } catch (Exception e) {
            report(id, false, "unexpected exception: " + e);
        }
    }

    // ---------- Section D ----------

    private static void sectionD() {
        String prog = samples + "/append_one.txt";
        mainRejects("I01", prog, "10 1", null, "Machine Setup Error");
        mainRejects("I02", prog, "10\t1", null, "Machine Setup Error");
        mainRejects("L01", prog, "101", "0", "Machine Setup Error");
        mainRejects("L02", prog, "101", "-3", "Machine Setup Error");
        mainRejects("L03", prog, "101", "abc", "Invalid step limit");
        mainRejects("L04", prog, "101", "2.5", "Invalid step limit");
    }

    /** Runs the real Main and checks it stops with an error and never starts the machine. */
    private static void mainRejects(String id, String prog, String input, String limit, String expectedText) {
        String[] args = (limit == null)
                ? new String[] { prog, input }
                : new String[] { prog, input, limit };
        String[] result = runMain(args);
        String out = result[0];
        String err = result[1];
        boolean ok = err.contains(expectedText) && !out.contains("Status:");
        report(id, ok, "error shown: " + err.trim() + (out.contains("Status:") ? " (but the machine started!)" : ""));
    }

    // ---------- Helpers ----------

    private static Program load(String file) throws Exception {
        List<String> lines = Files.readAllLines(Path.of(samples, file));
        return Parser.parse(lines);
    }

    private static String tapeText(Machine m, int cells) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cells; i++) {
            sb.append(m.getTape().read(i));
        }
        return sb.toString();
    }

    private static String describe(Machine m, int cells) {
        return m.getStatus() + ", " + m.getSteps() + " steps, tape = "
                + tapeText(m, cells) + ", head = " + m.getHead();
    }

    private static String snapshot(Machine m) {
        return m.getStatus() + "/steps=" + m.getSteps() + "/head=" + m.getHead()
                + "/pc=" + m.getPc() + "/tape=" + tapeText(m, 20);
    }

    private static String capture(Runnable action) {
        PrintStream old = System.out;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        PrintStream temp = new PrintStream(buf);
        System.setOut(temp);
        try {
            action.run();
        } finally {
            temp.flush();
            System.setOut(old);
        }
        return buf.toString();
    }

    private static String[] runMain(String[] args) {
        PrintStream oldOut = System.out;
        PrintStream oldErr = System.err;
        ByteArrayOutputStream outBuf = new ByteArrayOutputStream();
        ByteArrayOutputStream errBuf = new ByteArrayOutputStream();
        PrintStream tempOut = new PrintStream(outBuf);
        PrintStream tempErr = new PrintStream(errBuf);
        System.setOut(tempOut);
        System.setErr(tempErr);
        try {
            Main.main(args);
        } finally {
            tempOut.flush();
            tempErr.flush();
            System.setOut(oldOut);
            System.setErr(oldErr);
        }
        return new String[] { outBuf.toString(), errBuf.toString() };
    }

    private static void report(String id, boolean ok, String actual) {
        if (ok) {
            passed++;
        } else {
            failed++;
        }
        System.out.println(id + "  " + (ok ? "PASS" : "FAIL") + "  " + actual);
    }
}
