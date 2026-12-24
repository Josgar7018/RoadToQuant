"""Makes the lesson narration with Dubstitute's speech engine (Piper 1.6, voice en_US-bryce-medium).

Reads items.jsonl (from NarrationDump), and for every clip not already in cache/ writes:
  cache/<key>.npy   int16 mono audio at 12 kHz
  cache/<key>.json  {"start": [...ms], "end": [...ms], "fallback": bool}  one entry per chunk (-1 = says nothing)

Word timings come from Piper's own phoneme alignments, so the highlight lands on the word being said.
"""
import difflib
import json
import os
import sys
import time

import numpy as np
from scipy.signal import resample_poly
from piper import PiperVoice

HERE = os.path.dirname(os.path.abspath(__file__))
CACHE = os.path.join(HERE, "cache")
# the voice model: set RTQ_VOICE to its .onnx file (Dubstitute keeps it in piper_voices/), or put it in voice/ here
MODEL = os.environ.get("RTQ_VOICE") or os.path.join(HERE, "voice", "en_US-bryce-medium.onnx")
OUT_RATE = 12000
GAP_S = 0.15  # a short breath between sentences

PUNCT_ONLY = set(".,;:!?-–—'\"()[]")


def groups(phonemes):
    """Split a phoneme list into words (at spaces), dropping punctuation-only bits."""
    out, cur = [], []
    for p in phonemes:
        if p == " ":
            if cur:
                out.append(cur)
            cur = []
        elif p not in ("^", "$", "_"):
            cur.append(p)
    if cur:
        out.append(cur)
    return [g for g in out if any(ch not in PUNCT_ONLY for ch in "".join(g))]


def word_count(voice, text):
    if not text.strip():
        return 0, 0
    n = 0
    ph = 0
    for sent in voice.phonemize(text):
        gs = groups(sent)
        n += len(gs)
        ph += sum(len(g) for g in gs)
    return n, ph


SKIP = set(" ^$_ˈˌː") | PUNCT_ONLY


def iso_chars(voice, chunk):
    """The phoneme characters of one chunk said on its own (no stress marks, spaces or punctuation)."""
    if not chunk.strip():
        return ""
    return "".join(p for sent in voice.phonemize(chunk) for p in sent if p not in SKIP)


def synth(voice, chunks):
    text = " ".join(c for c in chunks if c)
    audio = []
    tl = []  # timeline: (phoneme char, start sample, end sample)
    cursor = 0
    rate = 22050
    gap = None
    for k, ch in enumerate(voice.synthesize(text, include_alignments=True)):
        rate = ch.sample_rate
        if gap is None:
            gap = np.zeros(int(GAP_S * rate), dtype=np.int16)
        if k > 0:
            audio.append(gap)
            cursor += len(gap)
        a = ch.audio_int16_array
        audio.append(a)
        pos = cursor
        for al in ch.phoneme_alignments or []:
            n = int(al.num_samples)
            if al.phoneme not in SKIP:
                tl.append((al.phoneme, pos, pos + n))
            pos += n
        cursor += len(a)
    full = np.concatenate(audio) if audio else np.zeros(1, dtype=np.int16)
    # line up each chunk's own phonemes with the spoken stream (in context words merge and vowels shift a little)
    iso = []
    owner = []
    for k, c in enumerate(chunks):
        cs = iso_chars(voice, c)
        iso.extend(cs)
        owner.extend([k] * len(cs))
    stream = [t[0] for t in tl]
    sm = difflib.SequenceMatcher(None, iso, stream, autojunk=False)
    first = {}
    last = {}
    for blk in sm.get_matching_blocks():
        for d in range(blk.size):
            k = owner[blk.a + d]
            ti = blk.b + d
            first.setdefault(k, ti)
            last[k] = ti
    start = [-1] * len(chunks)
    end = [-1] * len(chunks)
    missing = 0
    for k, c in enumerate(chunks):
        if not c.strip() or not iso_chars(voice, c):
            continue
        if k in first:
            start[k] = tl[first[k]][1]
            end[k] = tl[last[k]][2]
        else:
            missing += 1
    # chunks that matched nothing: place them between their neighbours
    for k, c in enumerate(chunks):
        if start[k] < 0 and c.strip() and iso_chars(voice, c):
            prev_end = max([end[j] for j in range(k) if end[j] >= 0], default=0)
            nxt = [start[j] for j in range(k + 1, len(chunks)) if start[j] >= 0]
            nxt_start = nxt[0] if nxt else len(full)
            start[k] = prev_end
            end[k] = max(prev_end + 1, nxt_start)
    # keep them in order and non-overlapping
    for k in range(1, len(chunks)):
        if start[k] >= 0:
            prev = [end[j] for j in range(k) if end[j] >= 0]
            if prev and start[k] < prev[-1]:
                start[k] = prev[-1]
                end[k] = max(end[k], start[k] + 1)
    to_ms = lambda s: -1 if s < 0 else int(round(s * 1000.0 / rate))
    start = [to_ms(s) for s in start]
    end = [to_ms(e) for e in end]
    out = resample_poly(full.astype(np.float32), OUT_RATE, rate)
    out = np.clip(np.round(out), -32768, 32767).astype(np.int16)
    return out, start, end, missing > 0


def main():
    items = [json.loads(l) for l in open(sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, "items.jsonl"))]
    uniq = {}
    for it in items:
        uniq.setdefault(it["key"], it)
    os.makedirs(CACHE, exist_ok=True)
    todo = [it for k, it in uniq.items() if not os.path.exists(os.path.join(CACHE, k + ".json"))]
    print(f"{len(uniq)} clips, {len(todo)} to make", flush=True)
    voice = PiperVoice.load(MODEL, include_alignments=True)
    t0 = time.time()
    secs = 0.0
    fb = 0
    for n, it in enumerate(todo):
        audio, start, end, fallback = synth(voice, it["chunks"])
        np.save(os.path.join(CACHE, it["key"] + ".npy"), audio)
        with open(os.path.join(CACHE, it["key"] + ".json.tmp"), "w") as f:
            json.dump({"start": start, "end": end, "fallback": fallback}, f)
        os.replace(os.path.join(CACHE, it["key"] + ".json.tmp"), os.path.join(CACHE, it["key"] + ".json"))
        secs += len(audio) / OUT_RATE
        fb += fallback
        if n % 25 == 0 or n == len(todo) - 1:
            el = time.time() - t0
            print(f"{n + 1}/{len(todo)}  audio {secs / 60:.1f} min  elapsed {el / 60:.1f} min  fallbacks {fb}", flush=True)
    print("SYNTH DONE", flush=True)


if __name__ == "__main__":
    main()
