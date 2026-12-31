<script setup lang="ts">
import { onBeforeUnmount, ref, watchEffect } from 'vue'
import coffee from '../../assets/campus-exp/banner-coffee.webp'
import shops from '../../assets/campus-exp/banner-shops.webp'
import journal from '../../assets/campus-exp/banner-journal.webp'

const slides = [
  { image: coffee, name: '课间咖啡' },
  { image: shops, name: '周边小店' },
  { image: journal, name: '探店分享' },
]
const current = ref(0)
const motion = window.matchMedia('(prefers-reduced-motion: reduce)')
const paused = ref(motion.matches)
function syncMotion() { paused.value = motion.matches }
motion.addEventListener('change', syncMotion)
onBeforeUnmount(() => motion.removeEventListener('change', syncMotion))

watchEffect(cleanup => {
  if (paused.value) return
  const next = (current.value + 1) % slides.length
  const timer = window.setTimeout(() => { current.value = next }, 5500)
  cleanup(() => window.clearTimeout(timer))
})
</script>

<template>
  <section class="campus-carousel" aria-label="校园生活插画" aria-roledescription="轮播图">
    <div class="panorama" aria-hidden="true">
      <img v-for="(slide, i) in slides" :key="slide.name" :src="slide.image" alt=""
        :class="{ active: current === i }" :fetchpriority="i === 0 ? 'high' : 'low'" />
    </div>
    <div class="controls">
      <button v-for="(slide, i) in slides" :key="slide.name" type="button"
        :aria-label="'展示' + slide.name + '插画'" :aria-pressed="current === i" @click="current = i">
        <span />
      </button>
      <button type="button" :aria-label="paused ? '播放轮播图' : '暂停轮播图'" @click="paused = !paused">
        <svg width="12" height="12" viewBox="0 0 12 12" fill="currentColor" aria-hidden="true">
          <path :d="paused ? 'M2 1L11 6L2 11Z' : 'M2 1h3v10H2zM7 1h3v10H7z'" />
        </svg>
      </button>
    </div>
  </section>
</template>

<style scoped>
.campus-carousel { position: absolute; inset: 0 0 0 36%; border-radius: inherit; overflow: hidden; }
.panorama { position: absolute; inset: 0; mask-image: linear-gradient(to right, transparent, #000 32%); }
.panorama img {
  position: absolute; inset: 0; width: 100%; height: 100%; object-fit: cover;
  object-position: 62% center; opacity: 0; transition: opacity .8s ease;
}
.panorama img.active { opacity: 1; }
.controls {
  position: absolute; bottom: 12px; right: 14px; display: flex; padding: 0 4px;
  border-radius: 24px; background: #fffefaeb; box-shadow: 0 2px 8px #17397924;
}
.controls button {
  display: grid; place-items: center; width: 28px; height: 30px; border: none;
  padding: 0; background: transparent; color: #174abe; cursor: pointer; border-radius: 16px;
}
.controls span { width: 7px; height: 7px; background: #889cbe; border-radius: 8px; }
.controls [aria-pressed=true] span { width: 19px; background: currentColor; }
@media (max-width: 900px) {
  .campus-carousel { left: 39%; }
  .panorama { mask-image: linear-gradient(to right, transparent, #000 44%); }
}
@media (max-width: 680px) {
  .campus-carousel { left: 43%; }
  .controls { bottom: 16px; right: 8px; }
  .controls button { width: 25px; height: 32px; }
  .panorama { mask-image: linear-gradient(to right, transparent, #000 52%); }
}
@media (max-width: 480px) {
  .panorama::after { content: ""; position: absolute; inset: 0; background: radial-gradient(ellipse 58% 63% at 10% 10%, #f4f8ff 32%, transparent); }
  .controls { right: 5px; padding: 0; z-index: 2; }
  .controls button { min-height: 32px; min-width: 24px; padding: 0; }
}
@media (prefers-reduced-motion: reduce) {
  .panorama img { transition: none; }
}
</style>
