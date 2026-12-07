import { ref, onMounted, onUnmounted } from "vue";
export function useMobileLayout() {
  const query = window.matchMedia("(max-width: 767px)");
  const isMobile = ref(query.matches);
  const update = (event) => {
    isMobile.value = event.matches;
  };
  onMounted(() => query.addEventListener("change", update));
  onUnmounted(() => query.removeEventListener("change", update));
  return isMobile;
}
