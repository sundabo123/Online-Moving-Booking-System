<template>
  <div class="movie-card" @click="router.push('/movieDetails/'+props.info.id)">
    <el-image style="width: 100%; aspect-ratio: 2/3; border-radius: 6px;" fit="cover"
              :src="props.info.mainImg">
      <template #error>
        <div style="height: 100%; display: flex; justify-content: center; align-items: center; background: #f5f7fa;">
          <el-icon><Picture /></el-icon>
        </div>
      </template>
    </el-image>
    
    <div style="padding: 8px 0;">
      <el-text size="large" tag="b" truncated style="display: block; margin-bottom: 5px;">
        {{ props.info.name }}
      </el-text>
      
      <div style="display: flex; justify-content: space-between; align-items: center;">
        <div style="display: flex; align-items: center;">
          <el-rate
            v-model="props.info.score"
            disabled
            allow-half
            text-color="#ff9900"
            score-template="{value}"
            style="font-size: 14px;"
          />
          <span style="color: #ff9900; margin-left: 5px; font-weight: bold;">{{ props.info.score }}</span>
        </div>
        
        <el-tag size="small" type="danger" effect="plain">
          {{ formatBoxOffice(props.info.boxOffice) }}
        </el-tag>
      </div>
    </div>
  </div>
</template>

<script setup>
import { defineProps, ref, toRaw } from "vue";
import request from "@/utils/http.js";
import router from "@/router/index.js";
import { Picture } from '@element-plus/icons-vue';

const props = defineProps({
  info: {
    type: Object,
    default: {},
  }
});

// 格式化票房数据
function formatBoxOffice(boxOffice) {
  if (!boxOffice) return '0元';
  
  // 如果票房数据大于等于1亿
  if (boxOffice >= 100000000) {
    return (boxOffice / 100000000).toFixed(1) + '亿';
  }
  // 如果票房数据大于等于1万
  else if (boxOffice >= 10000) {
    return (boxOffice / 10000).toFixed(1) + '万';
  }
  // 其他情况直接返回数字
  else {
    return boxOffice + '元';
  }
}
</script>

<style scoped>
.movie-card {
  cursor: pointer;
  transition: all 0.3s;
}
.movie-card:hover {
  transform: translateY(-5px);
}
</style>