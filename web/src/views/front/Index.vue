<template>
  <div style="margin: 0 auto;">

    <div style="background-color: white;height: 128px;">
      <el-row :gutter="10" style="width: 65%;margin: 0 auto;padding-top: 40px">
        <el-col :span="4">

        </el-col>
        <el-col :span="14">
          <div style="text-align: center">
            <el-input v-model="searchName" style="border:1px solid #c62f2d;width: 500px;height: 40px"
                      placeholder="请输入你感兴趣的电影">
              <template #append>
                <el-button icon="Search" @click="search"
                           style="height: 40px;background-color: #EF4238;border-color: #EF4238;color: white;border-radius:0px"
                >
                </el-button>
              </template>
            </el-input>
          </div>
        </el-col>
        <el-col :span="6">

        </el-col>
      </el-row>
    </div>

    <div style="width: 65%;margin: 0 auto;margin-top: 10px;">
      <el-space direction="vertical" alignment="left" size="large">


        <el-row :gutter="10">
          <el-col :span="16">
            <el-space direction="vertical" alignment="left" :size="10" style="width: 100%">
              <el-carousel height=" 380px">
                <el-carousel-item v-for="item in slideshow" :key="item" @click="openLink(item.link)">
                  <el-image style=" width: 100%; height: 380px" fit="fill"
                            :src="item.mainImg"
                  />
                </el-carousel-item>
              </el-carousel>
              <el-row :gutter="10">
                <el-col :span="12">
                  <el-image style=" width: 100%; height: 190px" fit="fill"
                            @click="openLink(leftAdvertising.link)"
                            :src="leftAdvertising.mainImg"
                  />
                </el-col>
                <el-col :span="12">
                  <el-image style=" width: 100%; height: 190px" fit="fill"
                            @click="openLink(rightAdvertising.link)"
                            :src="rightAdvertising.mainImg"
                  />
                </el-col>
              </el-row>
            </el-space>
          </el-col>
          <el-col :span="8">
            <el-card style="height: 580px;" shadow="hover">
              <template #header>
                <div style="display: flex; align-items: center; font-weight: bold; color: #EF4238;">
                  <el-icon style="margin-right: 5px;"><TrendCharts /></el-icon>
                  实时票房
                </div>
              </template>
              <div>
                <div v-for="(item,index) in movieBoxOfficeTop" style="cursor: pointer; padding: 8px 0;"
                     @click="openLink('/movieDetails/'+item.id)">
                  <el-space alignment="center">
                    <div>
                      <el-tag
                          v-if="index < 3"
                          type="danger"
                          style=" width: 24px; height: 24px; display: flex; justify-content: center; align-items: center;"
                          effect="dark"
                      >{{ index + 1 }}
                      </el-tag>
                      <el-tag
                          v-else
                          type="info"
                          style="width: 24px; height: 24px; display: flex; justify-content: center; align-items: center;"
                          effect="Plain"
                      >{{ index + 1 }}
                      </el-tag>
                    </div>
                    <span style="font-size: 14px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; max-width: 180px;">{{ item.name }}</span>

                  </el-space>
                  <span style="font-size: 14px; color: #EF4238;float: right">￥{{ item.boxOffice }}</span>
                  <!--最后一个不显示-->
                  <el-divider style="margin: 8px 0" v-if="index<movieBoxOfficeTop.length-1"/>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>


        <el-row :gutter="10" style="height: 400px">
          <el-col :span="19">
            <el-card>
              <template #header>
                电影上新
                <el-button type="text" style="float: right" @click="openLink('/movieList')">更多</el-button>
              </template>
              <el-row :gutter="20" style="width: 100%">
                <el-col :span="6" v-for="(item,index) in movieList"
                        :style="index>3 ? { marginTop: '20px',cursor: 'pointer' } : 'cursor: pointer'">
                  <MovieCard :info="item"></MovieCard>
                </el-col>
              </el-row>
            </el-card>
          </el-col>
          <el-col :span="5">
            <el-card>
              <template #header>
                猜你喜欢
              </template>
              <MovieCard :info="item" v-for="(item,index) in movieRecommend"
                    :style="index>0 ? { marginTop: '27px',cursor: 'pointer' } : 'cursor: pointer'"></MovieCard>
            </el-card>
          </el-col>
        </el-row>


      </el-space>
    </div>
  </div>
</template>
<script setup>
import {ref, toRaw} from "vue";
import request from "@/utils/http.js";
import MovieCard from "@/components/MovieCard.vue";
import { TrendCharts } from '@element-plus/icons-vue';


const slideshow = ref([])
getSlideshowList()


function getSlideshowList() {
  request.get("/slideshow/page", {
    params: {pageNum: 1, pageSize: 10}
  }).then(res => {
    slideshow.value = res.data.list
  })
}

const movieBoxOfficeTop = ref([])
getMovieBoxOfficeTopList()

function getMovieBoxOfficeTopList() {
  request.get("/movie/boxOfficeTop/8").then(res => {
    movieBoxOfficeTop.value = res.data
  })
}

const movieList = ref([])
getMovieList()

function getMovieList() {
  request.get("/movie/page", {
    params: {pageNum: 1, pageSize: 10}
  }).then(res => {
    movieList.value = res.data.list
  })
}


const searchName = ref('')

function search() {
  openLink('/movieList?name=' + searchName.value)
}

const leftAdvertising = ref({})
const rightAdvertising = ref({})


const advertisingList = ref([])
getAdvertisingList()

function getAdvertisingList() {
  request.get("/advertising/list").then(res => {
    advertisingList.value = res.data
    leftAdvertising.value = res.data.find(item => item.position === '轮播图左下侧')
    rightAdvertising.value = res.data.find(item => item.position === '轮播图右下侧')

  })
}

function openLink(link) {
  window.location.href = link
}

const movieRecommend = ref([])
getMovieRecommendList()

function getMovieRecommendList() {
  request.get("/movie/recommend/3").then(res => {
    movieRecommend.value = res.data
  })
}



</script>

<style scoped>
.slideshow-card .el-card {
  --el-card-padding: 0;
}

.custom-input {
  border: none; /* 去掉边框 */
  border-bottom: 2px solid orange; /* 设置底部边框颜色为橙色 */
  border-radius: 0; /* 去掉圆角 */
  box-shadow: none; /* 去掉阴影 */
}

.custom-input .el-input__inner {
  background-color: transparent; /* 设置背景为透明 */
  padding: 10px; /* 调整内边距 */
  color: #333; /* 设置字体颜色 */
}

.custom-input .el-input__inner:focus {
  outline: none; /* 去掉聚焦时的轮廓 */
  border-bottom: 2px solid orange; /* 聚焦时保持橙色边框 */
}
</style>
