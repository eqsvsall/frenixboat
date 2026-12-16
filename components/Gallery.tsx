"use client";

import { motion } from "motion/react";

type Photo = { src: string; width: number; height: number };

export default function Gallery({ photos }: { photos: Photo[] }) {
  return (
    <section className="gallery-section" id="galeri">
      <div className="container">
        <div className="section-head">
          <h2 className="section-title">Galeri</h2>
          <p className="section-note">
            Tiap kartu ikut bentuk aslinya — nggak dipotong paksa, biar fotonya tetap apa adanya.
          </p>
        </div>

        <div className="masonry">
          {photos.map((photo, i) => (
            <motion.figure
              key={photo.src}
              className="masonry-item"
              initial={{ opacity: 0, y: 36 }}
              whileInView={{ opacity: 1, y: 0 }}
              viewport={{ once: true, margin: "-10% 0px" }}
              transition={{ duration: 0.65, delay: (i % 4) * 0.08, ease: [0.22, 1, 0.36, 1] }}
            >
              <motion.div
                className="photo-card"
                style={{ aspectRatio: `${photo.width} / ${photo.height}` }}
                whileHover={{ y: -6, scale: 1.015 }}
                transition={{ duration: 0.35, ease: [0.22, 1, 0.36, 1] }}
              >
                {/* eslint-disable-next-line @next/next/no-img-element */}
                <img
                  src={photo.src}
                  alt={`Momen ${i + 1}`}
                  loading="lazy"
                  width={photo.width}
                  height={photo.height}
                />
                <span className="photo-index">{String(i + 1).padStart(2, "0")}</span>
              </motion.div>
            </motion.figure>
          ))}
        </div>
      </div>
    </section>
  );
}
