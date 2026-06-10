<template>
  <div v-for="item in availableMovieRoom"  v-if="availableMovieRoom.length>0"
       style="display: flex; justify-content: space-between; align-items: center;margin-bottom: 20px">
    <div>
      <el-space :direction="'vertical'" alignment="left">
        <h4>{{ item.name }}</h4>
        <el-space>
          <el-tag type="primary" effect="plain" v-for="label in item.label.split(',')">{{ label }}</el-tag>
        </el-space>
      </el-space>
    </div>
    <div>
      <el-space :direction="'vertical'" alignment="left">
        <span>
           {{ item.start_time }}
        </span>
        <span>
           {{ item.end_time }}
        </span>
      </el-space>

    </div>
    <div>
      <el-space size="large">
        <el-text style="color:red;" size="large">￥{{ item.price }}</el-text>
        <el-button type="primary" size="large" round @click="buy(item)" style="padding: 12px 25px;">立即购票
        </el-button>
      </el-space>
    </div>


    <el-dialog
        v-model="dialogOpen"
        v-if="dialogOpen"
        title="选择座位"
        width="800"
        append-to-body
    >
      <MovieSeatSelection :screeningPlanId="screeningPlanId"></MovieSeatSelection>
    </el-dialog>

  </div>
  <el-empty v-else description="暂无放映安排"></el-empty>
</template>
<script setup>

import {defineProps, ref, toRaw} from "vue";
import request from "@/utils/http.js";
import router from "@/router/index.js";
import MovieSeatSelection from "@/components/MovieSeatSelection.vue";

const props = defineProps({
  cinemaId: {
    type: Number,
    default: 0,
  },
  movieId: {
    type: Number,
    default: 0,
  }
});

const availableMovieRoom = ref([])

getAvailableMovieRoom()

function getAvailableMovieRoom() {
  request.get("/screeningPlan/selectAvailableMovieRoom/" + props.cinemaId + "/" + props.movieId).then(res => {
    availableMovieRoom.value = res.data;
  })
}

const dialogOpen = ref(false)

const screeningPlanId = ref()


function buy(item) {
  dialogOpen.value = true
  screeningPlanId.value = item.id
}

</script>

<style scoped>

</style>