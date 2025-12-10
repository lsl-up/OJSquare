<template>
  <div id="basicLayout">
    <a-layout style="min-height: 100vh">
      <a-layout-header class="header">
        <GlobalHeader />
      </a-layout-header>
      <a-layout-content :class="['content', { 'home-content': isHomePage }]">
        <router-view />
      </a-layout-content>
    </a-layout>
  </div>
</template>

<style scoped>
#basicLayout {
}

#basicLayout .header {
  margin-bottom: 0;
  padding: 0;
  background: transparent;
}

#basicLayout .content {
  background: linear-gradient(to right, #fefefe, #fff);
  margin-bottom: 0;
  padding: 20px;
}

#basicLayout .content.home-content {
  background: transparent;
  padding: 0;
}
</style>
<script>
import GlobalHeader from "@/components/GlobalHeader";
import { computed } from "vue";
import { useRoute } from "vue-router";

export default {
  components: { GlobalHeader },
  setup() {
    const route = useRoute();
    const isHomePage = computed(() => route.path === "/");
    return { isHomePage };
  },
};
</script>
