import Header from "@/components/Header";
import Hero from "@/components/Hero";
import Gallery from "@/components/Gallery";
import MusicPlayer from "@/components/MusicPlayer";
import Footer from "@/components/Footer";
import photos from "@/lib/photos-data.json";

export default function Home() {
  const heroPhoto = photos[9] ?? photos[0];
  const playerArt = photos[0];

  return (
    <main>
      <Header />
      <Hero bgSrc={heroPhoto.src} total={photos.length} />
      <Gallery photos={photos} />
      <MusicPlayer artSrc={playerArt.src} />
      <Footer />
    </main>
  );
}
