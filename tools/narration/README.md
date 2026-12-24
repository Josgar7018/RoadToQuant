# Recording the narration

The lessons are read aloud from recordings in `src/narration/`. Each recording belongs to one block of lesson text, so
when you change a lesson, the blocks you changed go quiet (the rest of the lesson still reads) until you record them.
Only new or changed text gets recorded; everything else is kept as it is.

You need the game compiled (Eclipse puts it in `bin/`) and Python with [Piper](https://github.com/OHF-Voice/piper1-gpl).
Dubstitute's Python already has Piper and the Bryce voice, so these steps use it. Run them from the project folder:

```bash
# 1. list every block of lesson text the narrator reads
javac -cp bin -d bin tools/narration/*.java
java -Djava.awt.headless=true -cp bin roadToQuant.NarrationDump tools/narration/items.jsonl

# 2. pick out the blocks that have no recording yet
java -cp bin roadToQuant.NarrationBuild todo tools/narration/items.jsonl src/narration tools/narration/todo.jsonl

# 3. record them (prints progress; about a minute per 10 minutes of speech)
DUB="$HOME/1. Coding/2. Dubstitute/dubstitute"
"$DUB/venv/bin/pip" install onnx scipy        # once: Piper needs onnx to report word timings
RTQ_VOICE="$DUB/piper_voices/en_US-bryce-medium.onnx" "$DUB/venv/bin/python" tools/narration/synth.py tools/narration/todo.jsonl

# 4. pack them into src/narration (keeps every recording that's still used, drops the rest)
java -cp bin roadToQuant.NarrationBuild tools/narration/items.jsonl tools/narration/cache src/narration
```

Step 4 prints `0 not made yet` when every block has a recording. Then commit `src/narration/`.

How it works: `Speech.java` turns each block into the words to say (math included: `\frac{a}{b}` is "a over b"), and
its key is a hash of those words, so changed text simply has a new key. `synth.py` has Piper say the words and uses
the timing of each sound Piper makes to find when each word starts, which is what moves the highlight.
`NarrationBuild` stores the audio as 4-bit ADPCM at 12 kHz, one file per lesson plus `common.rtqa` for lines many
lessons share (format at the top of `NarrationPack.java`).
