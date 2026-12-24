# Road to Quant

An offline desktop game for quant interview prep, written in plain Java (Swing, no libraries). It covers mental math, calculus, linear algebra, discrete math, probability, brainteasers, markets and options, and the Blind 75 coding problems in Java, all as skill trees with boss exams.

![Home screen](docs/screenshots/home.png)

- **192 lessons**: one for every math skill and every coding pattern. Each one is a click-through lesson: the idea, why it works, a worked example one step at a time, the common traps, then your turn
- **Read aloud** (press R in a lesson): every lesson is narrated, and the word being read is highlighted as it goes, so it's easy to keep your place
- **Calculus formula sheet** (F1 in calculus): five pages laid out like a printed exam sheet, opening at the formulas for the skill you're on
- **140 animated pictures** in the lessons: graphs, areas, trees, arrays and payoff charts that build up one step at a time as they're explained
- **174 math skills** that generate fresh problems every time, with typed answers checked by value and a worked solution after each one
- **All 75 Blind 75 problems** with a built-in Java editor and a judge that runs examples, edge cases, random tests and a timing test, like LeetCode
- **Step-by-step animations** of every coding solution: the array, list, tree or graph changes on screen while the line of code that does it lights up
- **Spaced review**: skills fade if you don't use them and come back for review on a schedule (1, 3, 7, 15, 33 days …)
- **Mock interviews**: 12 mixed questions in 25 minutes for a Trader, Researcher or Developer role
- **Practice only quizzes what you've learned**: reviews, mock interviews, Blitz and the Drill never ask about something you haven't covered yet
- **17 Java code tasks** inside the math sections, like Black-Scholes, Newton's method and a prime sieve
- **Study clock**: today's study time (coding and math) and your all-time total on the main menu
- Fully offline. Progress saves automatically.

## Sections

| # | Section | What's in it |
|---|---|---|
| 1 | Quick Maths | Timed mental math like trading-firm tests, a 2-minute arcade (Zetamac settings) and an 8-minute trader test |
| 2 | Calculus | Calc I to III: limits, derivatives, Riemann sums, integrals, volumes, series, partial derivatives, multivariable optimization, double integrals |
| 3 | Linear Algebra | Vectors, matrices, determinants, linear systems, eigenvalues, covariance and portfolios |
| 4 | Discrete Math | Logic, proofs and induction, number theory, recurrences, combinatorics, graphs, relations, Big-O |
| 5 | Probability & Stats | Counting, Bayes, expected value, distributions, CLT, tests, regression, random walks, Markov chains, martingales |
| 6 | Brainteasers | Classic interview puzzles: expected value, probability, games and strategy, logic, estimation |
| 7 | Markets & Options | Returns and compounding, bet sizing, market making, option payoffs, put-call parity, option pricing, risk and performance |
| 8 | Coding | The Blind 75 in Java, on a skill tree in NeetCode roadmap order |

![Skill tree](docs/screenshots/skill-tree.png)

## Running it

You need a **JDK, version 17 or newer** (a JDK, not just a JRE: the game compiles your Java solutions with the JDK's built-in compiler).

**Eclipse:** File > Import > General > Existing Projects into Workspace, pick this folder, then run `src/roadToQuant/App.java`.

**VS Code:** open this folder, open `src/roadToQuant/App.java` and click Run above `main` (or use the "Road to Quant" launch configuration).

**Command line:**

```
javac -d bin -encoding UTF-8 src/roadToQuant/*.java
java -cp bin:src roadToQuant.App
```

On Windows, use `bin;src` instead of `bin:src`.

**Or** download `RoadToQuant.jar` from the Releases page and double-click it (or run `java -jar RoadToQuant.jar`).

## How it works

### Lessons

Every skill starts with a short lesson (about 2 to 4 minutes). Click through it with Enter, or the arrow keys:

1. **The idea**: what it is and what to do.
2. **Why it works**: the reasoning in a few lines.
3. **The method**: the steps.
4. **Worked example**: a real problem solved one step at a time. The numbers come from the same generator as the practice problems, so they're always right. Press N for another example.
5. **Watch out**: the common mistakes.
6. **Your turn**: one problem with help allowed (a miss here doesn't count against you), then a practice set.

![A lesson's worked example](docs/screenshots/lesson-math.png)

A lesson opens by itself the first time you start a skill. After that it's the **Lesson** tag on each skill in the map (or K). If you miss a problem, a **Lesson (K)** button shows up, and the lesson's last page brings you back to that same problem. Exams and mock interviews have no lessons, on purpose.

The coding section has a **Java for interviews** lesson (HashMap, ArrayDeque, PriorityQueue, sorting with comparators, StringBuilder) and a lesson for each of the 17 patterns. Each pattern lesson covers when to reach for it, why it's fast, a code template you step through line by line, the common traps, and the problems that use it. The templates solve similar problems that aren't in the Blind 75, so they don't spoil any. Pattern lessons open the first time you start a problem in that pattern; after that use K on the coding map (J for the Java lesson) or the **Lesson** button on a problem.

![A coding pattern lesson](docs/screenshots/lesson-coding.png)

**Pictures.** 140 lessons open with a picture that builds up one step at a time: a secant line turning into a tangent, rectangles filling the area under a curve, two pointers closing in on an answer, a Bayes grid of 1,000 people. Enter moves it to the next step and its caption is read aloud; click the picture to replay a step.

![A lesson picture, step by step](docs/screenshots/lesson-picture.png)

**Read aloud.** Lessons can be narrated, with the word being read lit up as it goes. It starts off: press R (or the button at the top) to turn it on, and the setting is remembered. Then a new page is read from the top, each newly revealed step is read when it appears, and clicking a paragraph reads from there. The music dips while it talks. Math is read the way you'd say it: $\frac{x^2 + 1}{x - 3}$ is "x squared plus 1, over x minus 3".

### Skill trees and bosses

Each section is a tree of topics, and each topic has a few skills. Click a skill to get a set of 6 fresh problems. Mastery for each skill goes from 0 to 100%:

| Result | Mastery |
|---|---|
| Right first try, no help | +20 early, down to +10 near the top |
| Right after a miss or help | +4 |
| Show solution | −8 |

60% counts as solid. When every skill in a topic is solid, the topic's **boss exam** opens: 5 to 8 mixed problems, no help, one check each, and 80% to pass. Beating it unlocks the topics below. Bronze, Silver and Gold mean: boss beaten, every skill at 80%+, every skill at 100%.

**Mixed review** (R on the map) mixes the skills in a topic that you've learned, meaning you've gotten them right at least once.

### Working a problem

Problems are split into blanks to fill in order. For a Riemann sum, for example, you fill in Δx, then xᵢ, then Σ f(xᵢ), then the estimate.

| Key | Action |
|---|---|
| Enter | Check what you've typed (right blanks turn green) |
| H | Next step: shows the next blank's answer (counts as help) |
| G | Show solution: every answer plus the worked solution |
| 1–4 | Pick a multiple-choice option |
| Esc | Back to the map |

No hints appear unless you ask. The side panel has the topic's key formulas.

**Calculus formula sheet.** In the calculus section, F1 (or **Full formula sheet** in the side panel, or **Formula sheet** on the map) opens the full sheet: Derivatives & Limits, Integrals, Trig Identities, Trig Definitions (with the unit circle) and Algebra, laid out like a printed exam formula sheet. It opens at the formulas for the skill you're on. Click the tabs to change page, double-click a section to zoom to it (again for the whole page), and pin it to keep it up; pinned, it follows you to the next topic's formulas. Everywhere else, F1 is the Java cheat sheet.

![The calculus formula sheet, opened at the chain rule](docs/screenshots/formula-sheet.png)

![Worked solution](docs/screenshots/worked-solution.png)

**Typing answers** works like a calculator: `x^2`, `sqrt(x)`, `e^(3x)`, `ln(x)`, `sin(2x)`, `pi`, `5!`, `3/8`, `40%`. Implicit multiplication works (`2x`, `3sin(x)`), and `+C` is optional on antiderivatives. Fractions and decimals both count (decimals need 3+ significant figures). Vectors are typed `1, 2, 3`, matrices `1, 2; 3, 4`, and several answers `2, 5`. Answers are checked by value, so any equivalent form is right, and the line under each box shows how your answer was read.

### Daily review

Each skill has a review interval that grows every time you remember it: 1, 3, 7, 15, 33, 73 days, up to 6 months. When the interval passes, the skill is due ("review due" on the map). After that its strength starts to fade, down to half.

The home screen shows how many skills are due (press **R**). A review gives you one problem per due skill, most overdue first. Right first try brings the skill back to full strength and pushes the next review further out. A miss makes the fade stick and brings the skill back sooner. Bosses stay beaten, and Quick Maths doesn't fade (the arcade keeps it sharp).

### Mock interview

Press **I**, pick Trader, Researcher or Developer, and get 12 mixed questions in 25 minutes from the sections that job tests. There are no section labels, no help, and one check per question. 70% passes. When the clock runs out, whatever's left counts as missed, and the end screen shows your score for each section. Questions only come from skills you've learned, so a track opens once you've learned 3 skills in its sections.

![Mock interview](docs/screenshots/mock-interview.png)

### Quick Maths

Every skill is a 60-second round. Answers move on by themselves the moment they're right, with no Enter. Each skill has a target score, and topic bosses are a mixed round with a target.

- **2-minute arcade** (Q on the home screen): Zetamac's default settings. 40 is good; 60+ is trading-firm level.
- **8-minute trader test** (T on the Quick Maths map): 80 harder questions with decimals, fractions, percents and big products. Tab skips a question.

These two are fixed benchmarks on purpose: they match the real tests, so your scores compare to everyone else's.

### Java code tasks in the math sections

Some topics have Java tasks (marked `</>` on the map), judged the same way as the coding problems: Riemann sums, Newton's method, dice-sum probability, the binomial formula, sample variance, least-squares lines, matrix multiplication, determinants, linear systems, Sharpe ratio, max drawdown, binomial-tree option pricing, Black-Scholes, Euclid's gcd, fast modular powers, a prime sieve and Catalan numbers.

## The coding section (Blind 75)

For each problem you read it, write a real Java solution in the game's editor, then **Run** the examples and **Submit** to run everything: the examples, edge cases, about 30 random tests and one big input that catches solutions that are too slow (Time Limit Exceeded).

- **Watch it animated** (Watch tab or F5). Before you solve it, you get a preview with the code hidden, so it doesn't count as a hint. After you solve it, you get the full walkthrough on every example, plus your own input. Recursive problems also show the call stack and recursion tree. The walkthrough pauses a few times to ask what happens next. A speed race compares brute force with the optimal solution as the input grows.
- **Guided and recall.** New problems are guided, with hints that nudge rather than give the answer away. Solved problems come back for recall from a blank editor, with no hints, like an interview. A problem moves up a level (Solved, then Recalled, then Mastered) after a clean recall on a new day.
- **Code Blitz** (B on the home screen): rapid-fire rounds where you name the pattern, pick the Big-O, fill in the missing line or spot the bug. Every wrong code option is a real bug that compiles and fails the tests (`src/problems/mutants.txt`, 712 of them).
- **Drill** (D): pattern recognition with no typing.
- Blitz and the Drill only ask about problems you've learned (solved, or revealed the solution), so nothing gets spoiled. They open once you've learned 3.
- **Speedrun ghosts:** recall mode tracks your splits (first Run, examples pass, Accepted) against your personal best.
- **Java cheat sheet** (F1): a floating panel inside the game, in three looks (Light, Regular, Black).
- **Like LeetCode:** you write the same `class Solution { ... }` you'd paste into LeetCode. `java.util.*` is imported for you, `ListNode`, `TreeNode` and `Node` are supplied, and inputs and outputs use LeetCode's format.

![Coding problem with the animated walkthrough](docs/screenshots/coding-watch.png)

**Resize it your way.** The lines between the problem, the editor and the output are drag bars: they stay thin until your mouse gets close, then a handle lights up. Make the editor wider or taller, and the sizes stay the same for the next problem. The problem text re-wraps as it narrows; past a minimum width it slides behind the editor unchanged, and a slim **PROBLEM** tab on the left brings it back.

![Widening the editor: the problem re-wraps, and the drag bar's handle shows under the mouse](docs/screenshots/coding-resize.png)

### Editor keys (Cmd on a Mac, Ctrl elsewhere)

| Key | Action | Key | Action |
|---|---|---|---|
| Cmd+' | Run the examples | Cmd+Enter | Submit (all tests) |
| Tab / Shift+Tab | Indent / outdent | Cmd+/ | Comment lines |
| Cmd+L | Select the line | Cmd+D | Duplicate the line |
| Cmd+Z | Undo (Cmd+Shift+Z redo) | Cmd+= / Cmd+- | Bigger / smaller code |
| F5 | Watch it animated | F1 | Java cheat sheet (in calculus: the formula sheet) |
| F2 / F3 | Sound / music on-off | Esc | Back (when not typing) |

## XP, ranks and rewards

XP comes from learning, not grinding: solving first try, clean recalls, boss exams, passing mock interviews and remembering due reviews. Right answers in a row build a combo (×1.5 at 3, ×2 at 6, ×3 at 10), and every Accepted solution spins a bonus multiplier up to ×5.

Ranks are a career ladder: Applicant, Intern, Analyst, Junior Quant, Quant, Senior Quant, Portfolio Manager, Partner. A daily goal of 250 XP keeps a streak going. There are 63 badges, personal records and 6 editor themes that unlock as you level up. Every 50 minutes you get a short break reminder, and after 3 hours in a day the game suggests wrapping up.

## Your progress

Everything saves automatically in `~/.roadtoquant/` in your home folder (`progress.properties`, `rewards.properties`, `mastery.properties`, plus your code for each problem in `drafts/`). It's kept outside the project folder, so updating the code never touches it.

## Project structure

```
src/roadToQuant/   the game (App.java is the entry point)
src/problems/      the 75 coding problems, the 17 math code tasks, and the Blitz bugs
src/lessons/       the lessons, one plain text file per section (format at the top of Lessons.java)
src/narration/     the recorded narration (about 115 MB), one file per lesson (format at the top of NarrationPack.java)
src/*.wav          music and sound effects
src/cheatsheet.png the Java cheat sheet (replace it to use your own)
docs/screenshots/  the pictures in this README
tools/narration/   how the narration is recorded: re-run it after you change a lesson
```

A tour of the main files, if you want to read the code:

| File | What it does |
|---|---|
| `App.java` | The window, switching between screens, saving |
| `Course.java` | Sections, topics and skills: the skill trees |
| `QuickMaths.java`, `Calculus.java`, `LinearAlgebra.java`, `Discrete.java`, `Probability.java`, `Brainteasers.java`, `Markets.java` | The problem generators, one file per section |
| `Quiz.java` | A problem's blanks and how each kind of answer is checked |
| `Expr.java` | Parses and evaluates typed math like `3x^2 cos(x^3)`, and checks two expressions are equal by evaluating them at random points |
| `Stats.java` | Math helpers: normal CDF, combinations, exact fractions |
| `MathText.java` | A small TeX-style typesetter for fractions, roots, integrals, sums and matrices in problem text |
| `Plot.java` | Graphs drawn into problems (Riemann rectangles, areas, option payoffs) |
| `Mastery.java` | Skill mastery, bosses and the spaced-review schedule |
| `PracticeScreen.java`, `SpeedScreen.java`, `SectionScreen.java` | Working problems, timed rounds, and the skill-tree map |
| `Problem.java`, `ProblemBank.java` | The coding problem file format and loading |
| `Judge.java`, `Runner.java`, `Harness.java`, `Values.java` | Compiling your solution and running it against tests in a separate process |
| `Gen.java`, `Gen2.java` | Random tests and the big timing test for each coding problem |
| `Trace.java`, `Tracers*.java`, `Viz.java`, `WatchPanel.java` | The animated walkthroughs |
| `Blitz.java`, `Mutate.java` | Code Blitz questions and the believable bugs they use |
| `CheatSheet.java`, `FormulaSheet.java`, `SheetMath.java` | The floating sheet panel (F1), and the calculus formula sheet's pages and math typesetting |
| `Lessons.java`, `LessonScreen.java` | Loading the lessons from `src/lessons/` and the click-through lesson screen |
| `Art.java`, `ArtView.java`, `LessonArt.java`, `Arts*.java` | The lesson pictures: a small drawing kit, and each picture as a sequence of captioned steps |
| `Speech.java`, `NarrationPack.java`, `Narrator.java` | Reading lessons aloud: turning text and math into spoken words, the recorded clips with a time for every word, and playback with the highlight |
| `TuckPanel.java` | The problem panel that re-wraps, then slides behind the editor |
| `Rewards.java`, `Fx.java` | XP, badges and the visual effects |

Each coding problem is a plain text file in `src/problems/`. The format is described at the top of `Problem.java`: description, constraints, examples, extra test cases, hints, starter code, reference solution and an explanation. The reference solution is what your answers are compared against.

## Content

All lessons, pictures, problem write-ups, puzzles, worked solutions, sounds and music are original. Problem titles match LeetCode's so you can find them there too.

The narration was made with Dubstitute, my text-to-speech app, which uses [Piper](https://github.com/OHF-Voice/piper1-gpl) and the "Bryce" voice by Bryce Beattie (recorded from his own voice and released into the public domain). Piper also reports when each sound is spoken, which is how the highlight knows which word is being read. Audio is stored as 4-bit ADPCM at 12 kHz, which Java can play without any libraries.
