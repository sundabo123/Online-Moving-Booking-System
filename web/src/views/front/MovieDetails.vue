<template>
  <div style="width: 60%;margin: 0 auto;margin-top: 20px" v-if="info.id">
    <el-card v-if="info.id">
      <el-row :gutter="30">
        <el-col :span="8">
          <el-image
              :src="info.mainImg"
              style="width: 100%; height: 360px; object-fit: cover; border-radius: 8px; box-shadow: 0 4px 12px rgba(0,0,0,0.1);"
          />
        </el-col>
        <el-col :span="16">
          <el-space direction="vertical" alignment="left" style="width: 100%" size="large">
            <div style="margin-bottom: 10px;">
              <h1 style="margin: 0; color: #303133; font-size: 28px;">{{ info.name }}</h1>
            </div>
            <el-descriptions title="" :column="1" style="margin-bottom: 15px;">
              <el-descriptions-item label="导演" label-align="center">{{ info.director }}</el-descriptions-item>
              <el-descriptions-item label="主演" label-align="center">{{ info.protagonist }}</el-descriptions-item>
              <el-descriptions-item label="上映日期" label-align="center">{{ info.releaseDate }}</el-descriptions-item>
              <el-descriptions-item label="上映地点" label-align="center">{{
                  info.movieRegionName
                }}
              </el-descriptions-item>
              <el-descriptions-item label="时长" label-align="center">{{ info.duration }}分钟</el-descriptions-item>
            </el-descriptions>

            <el-space size="large" alignment="center">
              <el-statistic title="评分" :value="info.score" :precision="1">
                <template #suffix>
                  <el-icon style="color: #f7ba2a;">
                    <star-filled/>
                  </el-icon>
                </template>
              </el-statistic>
              <el-statistic title="票房" :value="info.boxOffice">
                <template #suffix>元</template>
              </el-statistic>

              <el-button type="info" size="large" round @click="removeCollect" v-if="info.movieCollectId"
                         style="margin-left: 15px;">
                <el-icon style="margin-right: 5px;">
                  <star/>
                </el-icon>
                取消收藏
              </el-button>
              <el-button type="warning" size="large" round @click="addCollect" v-if="!info.movieCollectId"
                         style="margin-left: 15px;">
                <el-icon style="margin-right: 5px;">
                  <star/>
                </el-icon>
                收藏
              </el-button>

            </el-space>
          </el-space>
        </el-col>
      </el-row>

      <el-divider></el-divider>

      <div class="movie-gallery">
        <h3>剧情简介</h3>
        <div v-html="info.intro"></div>
      </div>
      <div class="movie-gallery" v-if="info.imgs">
        <h3>剧照</h3>
        <el-row :gutter="20">
          <el-space wrap>
            <el-image :src="img" style="height: 300px" v-for="(img, index) in info.imgs.split(',')"
                      :preview-src-list="info.imgs.split(',')"
                      :initial-index="index"/>
          </el-space>


        </el-row>
      </div>
      <div class="movie-gallery">
        <h3>影院列表</h3>
        <div v-for="item in availableCinemaList" v-if="availableCinemaList.length>0"
             style="display: flex; justify-content: space-between; align-items: center;margin-bottom: 20px">
          <div>
            <el-space :direction="'vertical'" alignment="left">
              <h4>{{ item.nickname }}</h4>
              <el-text>{{ item.address }}</el-text>
              <el-space>
                <el-tag type="primary" effect="plain" v-for="label in item.label.split(',')">{{ label }}</el-tag>
              </el-space>
            </el-space>
          </div>
          <div>
            <el-space size="large">
              <el-text style="color:red;" size="large">￥{{ item.price }}起</el-text>
              <el-button type="primary" size="large" round @click="buy(item)" style="padding: 12px 25px;">选座购票
              </el-button>
            </el-space>
          </div>
        </div>
        <el-empty v-else description="暂无放映安排"></el-empty>
      </div>


    </el-card>
    <el-dialog
        v-model="selectMovieRoomDialogOpen"
        v-if="selectMovieRoomDialogOpen"
        title="请选择影厅"
        width="800"
    >
      <SelectMovieRoom :cinemaId="cinemaId" :movieId="id"></SelectMovieRoom>
    </el-dialog>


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


const route = useRoute()
const id = ref(route.params.id)
const info = ref({});

getInfo()

function getInfo() {
  request.get("/movie/selectById/" + id.value).then(res => {
    info.value = res.data;
  })
}


const availableCinemaList = ref([])

getAvailableCinemaList()

function getAvailableCinemaList() {
  request.get("/screeningPlan/selectAvailableCinema/" + id.value).then(res => {
    availableCinemaList.value = res.data;
  })
}


addBrowsingHistory();

/**
 * 添加浏览历史
 */
function addBrowsingHistory() {
  request.post("/movieBrowsingHistory/add", {movieId: id.value}).then(res => {

  })
}

function addCollect() {
  request.post("/movieCollect/add", {movieId: id.value}).then(res => {
    info.value.movieCollectId = res.data.id
  })
}


function removeCollect() {
  let ids = [
    info.value.movieCollectId
  ]
  request.delete("/movieCollect/delBatch", {data: ids}).then(res => {
    info.value.movieCollectId = null
  })
}


const selectMovieRoomDialogOpen = ref(false)
const cinemaId = ref()

function buy(item) {
  cinemaId.value = item.cinema_id
  selectMovieRoomDialogOpen.value = true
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
</style>
