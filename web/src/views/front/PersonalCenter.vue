<template>
  <div style="width: 75%;margin: 0 auto;margin-top: 20px" :key="activeName">
    <el-card>
      <el-tabs v-model="activeName" tab-position="left">
        <el-tab-pane label="电影收藏" name="movieCollect">
          <MovieCollect v-if="activeName==='movieCollect'"></MovieCollect>
        </el-tab-pane>
        <el-tab-pane label="电影浏览历史" name="movieBrowsingHistory">
          <MovieBrowsingHistory v-if="activeName==='movieBrowsingHistory'"></MovieBrowsingHistory>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import {ref} from "vue";
import {useRoute} from "vue-router";
import MovieCollect from "@/views/front/personalCenter/MovieCollect.vue";
import MovieBrowsingHistory from "@/views/front/personalCenter/MovieBrowsingHistory.vue";

const activeName = ref('movieCollect')
const route = useRoute()
if (route.query.type) {
  activeName.value = route.query.type
}
</script>

<style>

</style>