<script setup lang="ts">
import { onBeforeUnmount, ref, watchEffect } from 'vue'
import coffee from '../../assets/campus-exp/banner-coffee.webp'
import shops from '../../assets/campus-exp/banner-shops.webp'
import journal from '../../assets/campus-exp/banner-journal.webp'

import trade from '../../assets/campus-exp/banner-trade.webp'
import campus from '../../assets/campus-exp/banner-campus.webp'
import { useRouter } from 'vue-router'

const router = useRouter()
const emit = defineEmits<{ filter: [topic: 'coffee' | 'campus'] }>()
const slides = [
  { image: coffee, name: '课间咖啡', open: () => emit('filter', 'coffee') },
  { image: shops, name: '周边小店', open: () => router.push('/nearby') },
  { image: journal, name: '探店分享', open: () => router.push('/community') },
  { image: trade, name: '套餐拼团', open: () => router.push('/trade') },
  { image: campus, name: '校园专享', open: () => emit('filter', 'campus') },
]
const current = ref(0)
const motion = window.matchMedia('(prefers-reduced-motion: reduce)')
const locked = ref(motion.matches)
function syncMotion() { locked.value = motion.matches }
motion.addEventListener('change', syncMotion)
onBeforeUnmount(() => motion.removeEventListener('change', syncMotion))

watchEffect(cleanup => {
  if (locked.value) return
  const next = (current.value + 1) % slides.length
  const timer = window.setTimeout(() => { current.value = next }, 4500)
  cleanup(() => window.clearTimeout(timer))
})
</script>

<template>
  <section class="campus-carousel" aria-label="校园活动" aria-roledescription="轮播图">
    <button type="button" class="panorama" :aria-label="'查看' + slides[current].name" @click="slides[current].open()">
      <img v-for="(slide, i) in slides" :key="slide.name" :src="slide.image" alt=""
        :class="{ active: current === i }" :fetchpriority="i === 0 ? 'high' : 'low'" />
    </button>
    <div class="controls">
      <button v-for="(slide, i) in slides" :key="slide.name" type="button"
        :aria-label="'展示' + slide.name + '海报'" :aria-pressed="current === i" @click="current = i">
        <span />
      </button>
      <button type="button" :aria-label="locked ? '解锁轮播' : '锁定轮播'" @click="locked = !locked">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor"
          stroke-width="2" stroke-linecap="round" aria-hidden="true">
          <rect x="4" y="10" width="16" height="12" rx="3" />
          <path :d="locked ? 'M7 10V7a5 5 0 0 1 10 0v3' : 'M7 10V7a5 5 0 0 1 10 0'" />
          <path d="M12 15v2" />
        </svg>
      </button>
    </div>
  </section>
</template>

<style scoped>
.campus-carousel { position: relative; border-radius: inherit; overflow: hidden; }
.panorama {
  display: block; position: relative; width: 100%; aspect-ratio: 3;
  padding: 0; border: none; background: transparent; cursor: pointer;
  mask-image: linear-gradient(to right, transparent, #000 14%);
}
.panorama:focus-visible { outline: 3px solid #174abe; outline-offset: -4px; }
.panorama img {
  position: absolute; inset: 0; width: 100%; height: 100%; object-fit: contain;
  opacity: 0; transition: opacity .5s ease;
}
.panorama img.active { opacity: 1; }
.controls {
  position: absolute; bottom: 6px; right: 8px; display: flex; padding: 0 3px;
  border-radius: 24px; background: #fffefaeb; box-shadow: 0 2px 8px #17397924;
}
.controls button {
  display: grid; place-items: center; width: 26px; height: 30px; border: none;
  padding: 0; background: transparent; color: #174abe; cursor: pointer; border-radius: 16px;
}
.controls span { width: 7px; height: 7px; background: #889cbe; border-radius: 8px; }
.controls [aria-pressed=true] span { width: 17px; background: currentColor; }
@media (max-width: 1000px) {
  .controls { position: static; width: fit-content; margin: 4px 8px 5px auto; }
}
@media (prefers-reduced-motion: reduce) {
  .panorama img { transition: none; }
}
</style>
