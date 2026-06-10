<template>
  <div style="width:75%;margin: 0 auto;margin-top: 20px">
    <el-space direction="vertical" alignment="left" style="width: 100%">
      <el-card>
        <div>
          <div style="text-align: center">

            <el-input v-model="searchForm.name" style="border:1px solid #c62f2d;width: 500px;height: 40px"
                      placeholder="请输入你感兴趣的电影">
              <template #append>
                <el-button icon="Search" @click="search"
                           style="height: 40px;background-color: #EF4238;border-color: #EF4238;color: white;border-radius:0px"
                >
                </el-button>
              </template>
            </el-input>
          </div>
          <el-divider/>
          <el-form :model="form" label-width="auto">
            <el-form-item label="类型">
              <el-radio-group v-model="searchForm.movieTypeId" size="small" fill=" RGB(247, 77, 65)">
                <el-space wrap size="small">
                  <el-radio-button :label="item.label" :value="item.value" v-for="item in movieTypeList"
                                   @change="search"
                                   style="color: #ffb400"/>
                </el-space>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="区域">
              <el-radio-group v-model="searchForm.movieRegionId" size="small" fill=" RGB(247, 77, 65)">
                <el-space wrap size="small">
                  <el-radio-button :label="item.label" :value="item.value" v-for="item in movieRegionList"
                                   @change="search"
                                   style="color: #ffb400"/>
                </el-space>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="年份">
              <el-radio-group v-model="searchForm.movieYearsId" size="small" fill=" RGB(247, 77, 65)">
                <el-space wrap size="small">
                  <el-radio-button :label="item.label" :value="item.value" v-for="item in movieYearsList"
                                   @change="search"
                                   style="color: #ffb400"/>
                </el-space>
              </el-radio-group>
            </el-form-item>
          </el-form>
        </div>
      </el-card>

      <el-card style="width: 100%">

        <el-row :gutter="15">
          <el-col :span="4" v-for="item in listData" :key="item.id" style=" margin-bottom: 15px;">
            <MoveCard :info="item"   :key="item.id"  ></MoveCard>
          </el-col>
        </el-row>
        <div style="margin-top: 20px">
          <el-pagination
              @current-change="currentChange"
              @size-change="sizeChange"
              :page-size="pageInfo.pageSize"
              :current-page="pageInfo.currentPage"
              layout=" prev, pager, next"
              :total="pageInfo.total">
          </el-pagination>
        </div>
      </el-card>
    </el-space>
  </div>
</template>

<script setup>
import request from "@/utils/http.js";
import {Search} from '@element-plus/icons-vue'
import {ref, toRaw} from "vue";
import MoveCard from "@/components/MovieCard.vue";
import {useRoute} from "vue-router";

const searchFormComponents = ref();
const tableComponents = ref();

const listData = ref([]);
const pageInfo = ref({
  //当前页
  pageNum: 1,
  //分页大小
  pageSize: 12,
  //总条数
  total: 0
});
const searchForm = ref({
  name: "",
  movieTypeId: "",
  movieRegionId: "",
  movieYearsId: "",
});
const route = useRoute()
if (route.query.name) {
  searchForm.value.name = route.query.name
}

const movieTypeList = ref([])
const movieRegionList = ref([])
const movieYearsList = ref([])


getPageList()

/**
 * 获取分页数据
 */
function getPageList() {
  let data = Object.assign(toRaw(searchForm.value), toRaw(pageInfo.value))
  request.get("/movie/page", {
    params: data
  }).then(res => {
    listData.value = res.data.list
    pageInfo.value.total = res.data.total
  })
}

getMovieTypeList()

function getMovieTypeList() {
  request.get("/movieType/list").then(res => {
    movieTypeList.value = convertOption(res.data)
  })
}

getMovieRegion()

function getMovieRegion() {
  request.get("/movieRegion/list").then(res => {
    movieRegionList.value = convertOption(res.data)
  })
}


getMovieYears()

function getMovieYears() {
  request.get("/movieYears/list").then(res => {
    movieYearsList.value = convertOption(res.data)
  })
}

function convertOption(list) {
  list.unshift({
    name: "全部",
    id: ""
  })
  return list.map(item => {
    return {
      label: item.name,
      value: item.id
    }
  })
}


/**
 * 选择分页
 * @param e
 */
function currentChange(e) {
  pageInfo.value.pageNum = e
  getPageList()
}

/**
 * 改变分页数量
 * @param e
 */
function sizeChange(e) {
  pageInfo.value.pageSize = e
  getPageList()
  console.log(e)
}

/**
 * 搜索
 */
function search() {
  pageInfo.value.pageNum = 1
  getPageList()
}

/**
 * 重置搜索框
 */
function resetSearch() {
  searchFormComponents.value.resetFields();
  getPageList()
}


</script>

<style scoped>
</style>
