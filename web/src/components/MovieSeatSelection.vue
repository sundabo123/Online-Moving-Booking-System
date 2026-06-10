<template>
  <el-row :gutter="20">
    <el-col :span="16">
      <el-card style="text-align: center">

        <el-space direction="vertical" alignment="left" style="width: 100%" size="small">
          <el-space v-for="(item, index) in seatList" :key="index" size="small">
            <span style="color: #606266;width: 20px">{{ index + 1 }}</span>
            <el-checkbox v-model="item.checked" label="" size="large" v-for="(item, index) in seatList[index]"
                         :disabled="item.disabled" @change="seatChange">
              <template #icon>
                <i v-if="checked" class="el-icon-check"></i>
                <i v-else class="el-icon-circle-close"></i>
              </template>
            </el-checkbox>
          </el-space>

        </el-space>
      </el-card>
    </el-col>

    <el-col :span="8">
      <el-space direction="vertical" alignment="left" style="width: 100%" size="large">
        <el-space direction="vertical" alignment="left" style="width: 100%">
          <span>票价:  <span style="color: red">￥{{ screeningPlan.price }}/张</span> </span>
        </el-space>
        <el-space direction="vertical" alignment="left" style="width: 100%">
                <span>座位:
                  <el-space wrap>
                <el-tag type="danger"
                        v-for="item in seatSelected">{{ item.numberOfX }}排{{ item.numberOfY }}座</el-tag>
        </el-space>
                </span>
          <span>总价:  <span style="color: red">￥{{ sumMoviePrice }}</span> </span>
        </el-space>
        <el-button type="primary" @click="handleOk" color="#df2d2d">确认选座</el-button>
      </el-space>
    </el-col>

  </el-row>
</template>
<script setup>
import {computed, defineProps, ref, toRaw} from "vue";
import MoveCard from "@/components/MovieCard.vue";
import request from "@/utils/http.js";
import {ElMessage} from "element-plus";
import router from "@/router/index.js";

const props = defineProps({
  screeningPlanId: {
    type: Number,
    default: 0,
  }
});


const screeningPlan = ref({})

getScreeningPlan()

function getScreeningPlan() {
  request.get("/screeningPlan/selectById/" + props.screeningPlanId).then(res => {
    screeningPlan.value = res.data
    getMovieRoom()
  })
}

const movieRoom = ref({})

function getMovieRoom() {
  request.get("/movieRoom/selectById/" + screeningPlan.value.movieRoomId).then(res => {
    movieRoom.value = res.data
    getMovieOrder()
  })
}


const movieOrder = ref([])

function getMovieOrder() {
  request.get("/movieOrder/page", {
    params: {
      screeningPlanId: props.screeningPlanId,
      pageNum: 1,
      pageSize: 1000
    }
  }).then(res => {
    movieOrder.value = res.data.list
    buildSeatList()
    for (let i = 0; i < movieOrder.value.length; i++) {
      seatList.value[movieOrder.value[i].numberOfX - 1][movieOrder.value[i].numberOfY - 1].disabled = true
    }
  })
}


const seatList = ref([])


function buildSeatList() {
  for (let i = 0; i < movieRoom.value.numberOfX; i++) {
    let temp = []
    for (let j = 0; j < movieRoom.value.numberOfY; j++) {
      temp.push({
        checked: false,
        disabled: false
      })
    }
    seatList.value.push(temp)
  }
}


const sumMoviePrice = ref(0)
const seatSelected = ref([])

function seatChange() {
  let count = 0
  let seatSelectedTemp = []
  for (let i = 0; i < seatList.value.length; i++) {
    for (let j = 0; j < seatList.value[i].length; j++) {
      if (seatList.value[i][j].checked) {
        count++
        seatSelectedTemp.push({
          screeningPlanId: props.screeningPlanId,
          numberOfX: i + 1,
          numberOfY: j + 1
        })
      }
    }
  }
  sumMoviePrice.value = (count * screeningPlan.value.price).toFixed(0)
  seatSelected.value = seatSelectedTemp
}


const emit = defineEmits(['close']);

function handleOk() {
  request.post("/movieOrder/batch", seatSelected.value).then(res => {
    if (res.code === 200) {
      ElMessage({
        message: "操作成功",
        type: 'success'
      });
      window.open("/movieOrder", "_self")
    }
  })
}

</script>