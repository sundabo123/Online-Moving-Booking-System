<template>
  <div style="width: 60%;margin: 0 auto;margin-top: 20px" v-if="info.id">
    <el-card v-if="info.id">
      <el-row :gutter="30">
        <el-col :span="6">
          <el-image
              :src="info.avatarUrl"
              style="width: 100%; height: 200px; object-fit: cover; border-radius: 8px; box-shadow: 0 4px 12px rgba(0,0,0,0.1);"
          />
        </el-col>
        <el-col :span="18">
          <el-space direction="vertical" alignment="left" style="width: 100%" size="large">
            <div style="margin-bottom: 10px;">
              <h1 style="margin: 0; color: #303133; font-size: 28px;">{{ info.nickname }}</h1>
            </div>
            <el-descriptions title="" :column="1" style="margin-bottom: 15px;">
              <el-descriptions-item label="电话" label-align="center">{{ info.tel }}</el-descriptions-item>
              <el-descriptions-item label="邮箱" label-align="center">{{ info.email }}</el-descriptions-item>
              <el-descriptions-item label="地址" label-align="center">{{ info.address }}</el-descriptions-item>
              <el-descriptions-item label="标签" label-align="center">
                <el-space wrap>
                  <el-tag type="primary" effect="plain" v-for="label in info.label.split(',')">{{ label }}</el-tag>
                </el-space>
              </el-descriptions-item>
            </el-descriptions>
          </el-space>
        </el-col>
      </el-row>

      <el-divider></el-divider>

      <div class="movie-gallery">
        <h3>电影列表</h3>

        <div class="movie-carousel">
          <div class="movie-list">
            <div v-for="item in movieList" style="padding: 10px;" @click="movieId=item.id">
              <el-space alignment="center" direction="vertical">
                <el-image v-if="item.id!==movieId" style="height: 200px; aspect-ratio: 2/3; border-radius: 6px;"
                          fit="cover"
                          :src="item.mainImg">
                </el-image>
                <el-image v-else style="height: 220px; aspect-ratio: 2/3; border-radius: 6px;" fit="cover"
                          :src="item.mainImg">
                </el-image>

                <el-text size="large" tag="b" truncated style="display: block; margin-bottom: 5px;">
                  {{ item.name }}
                </el-text>
              </el-space>
            </div>
          </div>
        </div>
        <SelectMovieRoom :cinemaId="id" :movieId="movieId" :key="movieId"></SelectMovieRoom>
      </div>
    </el-card>


  </div>
</template>
<script setup>
import request from "@/utils/http.js";
import {ref} from "vue";
import {useRoute} from "vue-router";
import {Check, Close} from "@element-plus/icons-vue";
import {ElMessage} from "element-plus";
import router from "@/router/index.js";
import SelectMovieRoom from "@/components/SelectMovieRoom.vue";
import MovieCard from "@/components/MovieCard.vue";


const route = useRoute()
const id = ref(route.params.id)
const info = ref({});

getInfo()

function getInfo() {
  request.get("/cinema/selectById/" + id.value).then(res => {
    info.value = res.data;
  })
}

const movieList = ref([])
const movieId = ref()
getMovieList()

function getMovieList() {
  request.get("/movie/list").then(res => {
    movieList.value = res.data;
    movieId.value = res.data[0].id
  })
}


</script>

<style scoped>
/* 使用 ::v-deep 穿透作用域 */
::v-deep .content img {
  width: 100%;
}

.movie-gallery {
  margin-top: 30px;
  padding: 0 20px;
}

.movie-gallery h3 {
  font-size: 20px;
  margin-bottom: 20px;
  color: #333;
  border-left: 4px solid #409EFF;
  padding-left: 10px;
}


.movie-carousel {
  overflow-x: auto; /* 允许横向滚动 */
  overflow-y: hidden; /* 禁止纵向滚动 */
  white-space: nowrap; /* 防止换行 */
  padding: 10px; /* 可选，增加内边距 */
  margin-bottom: 20px;
}
/* 滚动条样式 */
.movie-carousel::-webkit-scrollbar {
  height: 8px; /* 滚动条的高度 */
}

.movie-carousel::-webkit-scrollbar-track {
  background: #f1f1f1; /* 滚动条轨道的颜色 */
  border-radius: 10px; /* 圆角 */
}

.movie-carousel::-webkit-scrollbar-thumb {
  background: #bbb7b7; /* 滚动条的颜色 */
  border-radius: 10px; /* 圆角 */
}

.movie-carousel::-webkit-scrollbar-thumb:hover {
  background: #9a9595; /* 滚动条悬停时的颜色 */
}
.movie-list {
  display: inline-flex; /* 使用 inline-flex 进行横向排列 */
}
</style>
