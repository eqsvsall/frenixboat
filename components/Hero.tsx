"use client";

import { useEffect, useRef } from "react";
import { gsap } from "gsap";
import { ScrollTrigger } from "gsap/ScrollTrigger";

gsap.registerPlugin(ScrollTrigger);

const TITLE = "Setiap foto punya nada sendiri";

export default function Hero({ bgSrc, total }: { bgSrc: string; total: number }) {
  const rootRef = useRef<HTMLDivElement>(null);
  const bgRef = useRef<HTMLImageElement>(null);
  const titleRef = useRef<HTMLHeadingElement>(null);

  useEffect(() => {
    const ctx = gsap.context(() => {
      const reduceMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
      const words = titleRef.current?.querySelectorAll<HTMLSpanElement>(".word");

      if (reduceMotion) {
        gsap.set(words ?? [], { opacity: 1, y: 0 });
        gsap.set(".hero-sub, .hero-meta", { opacity: 1 });
        return;
      }

      // title appears word by word as the hero scrolls through view
      gsap.set(words ?? [], { opacity: 0.08, y: 14 });
      gsap.to(words ?? [], {
        opacity: 1,
        y: 0,
        stagger: 0.09,
        ease: "power2.out",
        scrollTrigger: {
          trigger: rootRef.current,
          start: "top 85%",
          end: "top 15%",
          scrub: 0.6,
        },
      });

      gsap.to(".hero-sub", {
        opacity: 1,
        duration: 0.8,
        delay: 0.2,
        ease: "power2.out",
      });
      gsap.to(".hero-meta", {
        opacity: 1,
        duration: 0.8,
        delay: 0.4,
        ease: "power2.out",
      });

      // slow parallax drift on the backdrop photo while the hero scrolls away
      if (bgRef.current) {
        gsap.to(bgRef.current, {
          yPercent: 14,
          ease: "none",
          scrollTrigger: {
            trigger: rootRef.current,
            start: "top top",
            end: "bottom top",
            scrub: true,
          },
        });
      }
    }, rootRef);

    return () => ctx.revert();
  }, []);

  const words = TITLE.split(" ");

  return (
    <section className="hero" ref={rootRef}>
      <div className="hero-bg-wrap">
        {/* eslint-disable-next-line @next/next/no-img-element */}
        <img ref={bgRef} src={bgSrc} alt="" className="hero-bg" aria-hidden="true" />
        <div className="hero-scrim" />
      </div>

      <div className="container hero-content">
        <p className="eyebrow">galeri &middot; {total} foto</p>
        <h1 className="hero-title" ref={titleRef}>
          {words.map((w, i) => (
            <span className="word" key={i}>
              {w.toLowerCase() === "sendiri" ? <em>{w}</em> : w}
              {i < words.length - 1 ? "\u00A0" : ""}
            </span>
          ))}
        </h1>
        <p className="hero-sub">
          Bukan sekadar kumpulan gambar — tiap satu dipilih karena ingat satu momen,
          satu ekspresi, satu hari yang nggak mau dilupain.
        </p>
        <div className="hero-meta">
          <div className="hero-meta-item">
            <span className="hero-meta-num">{String(total).padStart(2, "0")}</span>
            <span className="hero-meta-label">potret</span>
          </div>
          <div className="hero-meta-item">
            <span className="hero-meta-num">01</span>
            <span className="hero-meta-label">lagu</span>
          </div>
          <div className="hero-meta-item">
            <span className="hero-meta-num">vintage</span>
            <span className="hero-meta-label">nuansa</span>
          </div>
        </div>
      </div>

      <div className="scroll-cue" aria-hidden="true">
        <span>scroll</span>
        <span className="scroll-cue-line" />
      </div>
    </section>
  );
}
