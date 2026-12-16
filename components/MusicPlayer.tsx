"use client";

import { useEffect, useRef, useState } from "react";
import { AnimatePresence, motion } from "motion/react";
import { Music, Pause, Play } from "lucide-react";

function formatTime(sec: number) {
  if (!Number.isFinite(sec)) return "0:00";
  const m = Math.floor(sec / 60);
  const s = Math.floor(sec % 60);
  return `${m}:${s.toString().padStart(2, "0")}`;
}

export default function MusicPlayer({ artSrc }: { artSrc: string }) {
  const [open, setOpen] = useState(false);
  const [playing, setPlaying] = useState(false);
  const [current, setCurrent] = useState(0);
  const [duration, setDuration] = useState(0);
  const audioRef = useRef<HTMLAudioElement>(null);

  useEffect(() => {
    const audio = audioRef.current;
    if (!audio) return;

    const onTime = () => setCurrent(audio.currentTime);
    const onMeta = () => setDuration(audio.duration);
    const onEnd = () => setPlaying(false);

    audio.addEventListener("timeupdate", onTime);
    audio.addEventListener("loadedmetadata", onMeta);
    audio.addEventListener("ended", onEnd);
    return () => {
      audio.removeEventListener("timeupdate", onTime);
      audio.removeEventListener("loadedmetadata", onMeta);
      audio.removeEventListener("ended", onEnd);
    };
  }, []);

  const toggleOpen = () => setOpen((v) => !v);

  const togglePlay = () => {
    const audio = audioRef.current;
    if (!audio) return;
    if (playing) {
      audio.pause();
      setPlaying(false);
    } else {
      audio.play();
      setPlaying(true);
    }
    if (!open) setOpen(true);
  };

  const onSeek = (e: React.ChangeEvent<HTMLInputElement>) => {
    const audio = audioRef.current;
    if (!audio) return;
    const value = Number(e.target.value);
    audio.currentTime = value;
    setCurrent(value);
  };

  return (
    <>
      <audio ref={audioRef} src="/audio/track.mp3" preload="metadata" />

      <AnimatePresence>
        {open && (
          <motion.div
            className="player-wrap"
            initial={{ opacity: 0, y: 24, scale: 0.96 }}
            animate={{ opacity: 1, y: 0, scale: 1 }}
            exit={{ opacity: 0, y: 16, scale: 0.97 }}
            transition={{ duration: 0.3, ease: [0.22, 1, 0.36, 1] }}
            role="dialog"
            aria-label="Pemutar lagu"
          >
            <div className="player-card">
              <div className="player-top">
                <div className="player-art">
                  {/* eslint-disable-next-line @next/next/no-img-element */}
                  <img src={artSrc} alt="" aria-hidden="true" />
                </div>
                <div className="player-info">
                  <p className="player-title">Satu Lagu, Satu Galeri</p>
                  <p className="player-artist">buat yang ada di tiap foto</p>
                </div>
                <button
                  type="button"
                  className="player-play"
                  onClick={togglePlay}
                  aria-label={playing ? "Jeda lagu" : "Putar lagu"}
                >
                  {playing ? <Pause size={16} /> : <Play size={16} style={{ marginLeft: 2 }} />}
                </button>
              </div>

              <div className="player-scrub">
                <input
                  type="range"
                  className="scrubber"
                  min={0}
                  max={duration || 0}
                  step={0.1}
                  value={current}
                  onChange={onSeek}
                  aria-label="Posisi lagu"
                />
                <div className="player-times">
                  <span>{formatTime(current)}</span>
                  <span>{formatTime(duration)}</span>
                </div>
              </div>
            </div>
          </motion.div>
        )}
      </AnimatePresence>

      <button
        type="button"
        className="music-fab"
        onClick={() => {
          if (!playing && !open) {
            togglePlay();
          } else {
            toggleOpen();
          }
        }}
        aria-label={open ? "Sembunyikan pemutar lagu" : "Buka pemutar lagu"}
        aria-expanded={open}
      >
        <span className="music-fab-ring" aria-hidden="true" />
        <Music size={22} />
      </button>
    </>
  );
}
